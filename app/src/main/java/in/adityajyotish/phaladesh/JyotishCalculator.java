package in.adityajyotish.phaladesh;

import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import io.github.intellecat.ephemera.*;

public final class JyotishCalculator {
    private static final String[] SIGNS={"मेष","वृषभ","मिथुन","कर्क","सिंह","कन्या","तुला","वृश्चिक","धनु","मकर","कुम्भ","मीन"};
    private static final String[] PLANETS={"सूर्य","चन्द्र","मंगल","बुध","गुरु","शुक्र","शनि","राहु","केतु"};
    private static final Body[] BODIES={Body.SUN,Body.MOON,Body.MARS,Body.MERCURY,Body.JUPITER,Body.VENUS,Body.SATURN,Body.MEAN_NODE,null};
    private static final String[] LORDS={"केतु","शुक्र","सूर्य","चन्द्र","मंगल","राहु","गुरु","शनि","बुध"};
    private static final int[] YEARS={7,20,6,10,7,18,16,19,17};
    private static final String[] NAK={"अश्विनी","भरणी","कृत्तिका","रोहिणी","मृगशिरा","आर्द्रा","पुनर्वसु","पुष्य","आश्लेषा","मघा","पूर्वा फाल्गुनी","उत्तरा फाल्गुनी","हस्त","चित्रा","स्वाती","विशाखा","अनुराधा","ज्येष्ठा","मूल","पूर्वाषाढ़ा","उत्तराषाढ़ा","श्रवण","धनिष्ठा","शतभिषा","पूर्वाभाद्रपद","उत्तराभाद्रपद","रेवती"};
    private static final double NAK_SPAN=360.0/27.0, YEAR_DAYS=365.2425;
    private JyotishCalculator(){}

    public static JSONObject calculate(String input) {
        try {
            JSONObject in=new JSONObject(input);
            String date=in.getString("dob"), time=in.getString("tob");
            String zone=in.optString("timezone","Asia/Kolkata");
            double lat=in.getDouble("lat"), lon=in.getDouble("lon");
            if(!Double.isFinite(lat) || !Double.isFinite(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) throw new IllegalArgumentException("अक्षांश/देशांतर सीमा से बाहर हैं।");
            if(zone==null || zone.trim().isEmpty() || !isValidTimeZone(zone)) throw new IllegalArgumentException("समय क्षेत्र सही नहीं है; भारत के लिए Asia/Kolkata रखें।");
            SimpleDateFormat fmt=new SimpleDateFormat("yyyy-MM-dd HH:mm",Locale.US);
            fmt.setLenient(false); fmt.setTimeZone(TimeZone.getTimeZone(zone));
            Date birth=fmt.parse(date+" "+time);
            if(birth==null) throw new IllegalArgumentException("जन्म तिथि/समय सही नहीं है।");
            double jd=Ephemera.julianDates(birth).getUt();
            double tt=Ephemera.utToTt(jd);
            double ayan=Ephemera.ayanamsa(Ayanamsa.LAHIRI,tt);
            double nut=Ephemera.nutation(tt).getLongitude();
            double correction=ayan+nut;
            HouseAngles angles=Ephemera.houseAngles(jd,lon,lat);
            double asc=norm(angles.getAscendant()-correction);
            JSONArray planets=new JSONArray();
            double moon=0;
            for(int i=0;i<BODIES.length;i++){
                double tropical;
                boolean retro=false;
                if(BODIES[i]==null){ tropical=0; }
                else {
                    Position p=Ephemera.position(BODIES[i],jd,true);
                    if(p==null) throw new IllegalStateException("ग्रह स्थिति उपलब्ध नहीं: "+PLANETS[i]);
                    tropical=p.getLongitude(); retro=p.isRetrograde();
                }
                double sid=i==8?norm(planets.getJSONObject(7).getDouble("longitude")+180):norm(tropical-correction);
                if(i==1) moon=sid;
                int sign=(int)Math.floor(sid/30.0);
                JSONObject p=new JSONObject();
                p.put("name",PLANETS[i]); p.put("longitude",sid); p.put("sign",SIGNS[sign]);
                p.put("signIndex",sign); p.put("degree",sid%30); p.put("retrograde",retro);
                p.put("house",((sign-(int)Math.floor(asc/30.0)+12)%12)+1);
                planets.put(p);
            }
            JSONArray houses=new JSONArray();
            int lagnaSign=(int)Math.floor(asc/30.0);
            for(int h=0;h<12;h++){
                JSONObject x=new JSONObject(); x.put("house",h+1); x.put("sign",SIGNS[(lagnaSign+h)%12]); houses.put(x);
            }
            JSONObject out=new JSONObject();
            out.put("ayanamsa",ayan); out.put("julianDayUT",jd); out.put("ascendant",asc);
            out.put("lagnaSign",SIGNS[lagnaSign]); out.put("mc",norm(angles.getMc()-correction));
            out.put("planets",planets); out.put("houses",houses);
            out.put("dasha",dasha(moon,birth.getTime()));
            out.put("advanced",AdvancedJyotish.build(birth,lat,lon,ayan,moon,asc,planets));
            out.put("engine","Ephemera DE440-series; Lahiri; apparent geocentric positions");
            return out;
        } catch(Exception e) {
            JSONObject error=new JSONObject();
            try { error.put("error",e.getMessage()==null?"गणना में त्रुटि":e.getMessage()); } catch(Exception ignored){}
            return error;
        }
    }

    private static JSONObject dasha(double moon,long birthMillis) throws Exception {
        double l=norm(moon);
        int n=(int)Math.floor(l/NAK_SPAN);
        double elapsed=(l-n*NAK_SPAN)/NAK_SPAN;
        int start=n%9;
        double balance=YEARS[start]*(1-elapsed);
        JSONArray periods=new JSONArray();
        long birthStart=birthMillis;
        long cursor=birthMillis-(long)(YEARS[start]*elapsed*YEAR_DAYS*86400000.0);
        for(int k=0;k<9;k++){
            int idx=(start+k)%9;
            long mdEnd=cursor+(long)(YEARS[idx]*YEAR_DAYS*86400000.0);
            long visibleStart=Math.max(cursor,birthStart);
            JSONObject md=new JSONObject();
            md.put("lord",LORDS[idx]);
            md.put("years",(mdEnd-visibleStart)/(YEAR_DAYS*86400000.0));
            md.put("start",date(visibleStart)); md.put("end",date(mdEnd));
            JSONArray ad=new JSONArray();
            long adCursor=cursor;
            for(int j=0;j<9;j++){
                int sub=(idx+j)%9;
                long adEnd=adCursor+(long)(YEARS[idx]*YEARS[sub]/120.0*YEAR_DAYS*86400000.0);
                if(adEnd>birthStart){
                    JSONObject a=new JSONObject();
                    a.put("lord",LORDS[sub]); a.put("start",date(Math.max(adCursor,birthStart))); a.put("end",date(adEnd));
                    ad.put(a);
                }
                adCursor=adEnd;
            }
            md.put("antardasha",ad); periods.put(md); cursor=mdEnd;
        }
        JSONObject result=new JSONObject();
        result.put("nakshatra",NAK[n]); result.put("birthLord",LORDS[start]);
        result.put("balanceYears",balance); result.put("periods",periods);
        return result;
    }
    private static boolean isValidTimeZone(String id){
        for(String available:TimeZone.getAvailableIDs()) if(available.equals(id)) return true;
        return false;
    }
    private static String date(long ms){SimpleDateFormat f=new SimpleDateFormat("dd-MM-yyyy",new Locale("hi","IN"));f.setTimeZone(TimeZone.getTimeZone("Asia/Kolkata"));return f.format(new Date(ms));}
    private static double norm(double x){x%=360;return x<0?x+360:x;}
}
