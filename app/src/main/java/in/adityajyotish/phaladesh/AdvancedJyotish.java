package in.adityajyotish.phaladesh;

import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import io.github.intellecat.ephemera.*;

final class AdvancedJyotish {
    private static final String[] SIGNS={"मेष","वृषभ","मिथुन","कर्क","सिंह","कन्या","तुला","वृश्चिक","धनु","मकर","कुम्भ","मीन"};
    private static final String[] NAK={"अश्विनी","भरणी","कृत्तिका","रोहिणी","मृगशिरा","आर्द्रा","पुनर्वसु","पुष्य","आश्लेषा","मघा","पूर्वा फाल्गुनी","उत्तरा फाल्गुनी","हस्त","चित्रा","स्वाती","विशाखा","अनुराधा","ज्येष्ठा","मूल","पूर्वाषाढ़ा","उत्तराषाढ़ा","श्रवण","धनिष्ठा","शतभिषा","पूर्वाभाद्रपद","उत्तराभाद्रपद","रेवती"};
    private static final String[] NAMES={"सूर्य","चन्द्र","मंगल","बुध","गुरु","शुक्र","शनि","राहु","केतु"};
    private static final String[] LORD={"केतु","शुक्र","सूर्य","चन्द्र","मंगल","राहु","गुरु","शनि","बुध"};
    private static final int[] YEARS={7,20,6,10,7,18,16,19,17};
    private static final int[] SIGN_LORD={2,5,3,1,0,3,5,2,4,6,6,4};
    private static final double NAK_SPAN=360.0/27.0, YEAR_DAYS=365.2425;
    private AdvancedJyotish(){}

    static JSONObject build(Date birth,double lat,double lon,double ayan,double moon,double asc,JSONArray natal) throws Exception {
        JSONObject out=new JSONObject();
        int lagna=(int)(asc/30.0), seventh=(lagna+6)%12;
        int lagnesh=SIGN_LORD[lagna], seventhLord=SIGN_LORD[seventh];
        double[] positions=new double[9];
        for(int i=0;i<9;i++) positions[i]=natal.getJSONObject(i).getDouble("longitude");
        JSONArray nav=new JSONArray(), nakshatras=new JSONArray();
        for(int i=0;i<9;i++){
            double x=positions[i], inSign=x%30.0;
            int d9=navamsaSign(x);
            int nk=nakshatraIndex(x), pada=nakshatraPada(x);
            JSONObject n=new JSONObject(); n.put("planet",NAMES[i]); n.put("sign",SIGNS[d9]); n.put("signIndex",d9);
            n.put("degree",norm(x*9.0)%30.0); n.put("house",((d9-(int)(norm(asc*9.0)/30.0)+12)%12)+1); nav.put(n);
            JSONObject q=new JSONObject(); q.put("planet",NAMES[i]); q.put("nakshatra",NAK[nk]); q.put("pada",pada); nakshatras.put(q);
        }
        out.put("navamsa",nav); out.put("nakshatras",nakshatras);
        out.put("lagnesh",NAMES[lagnesh]); out.put("seventhLord",NAMES[seventhLord]);
        out.put("seventhHouseSign",SIGNS[seventh]);
        JSONArray aspects=new JSONArray();
        for(int i=0;i<9;i++){
            int from=(int)(positions[i]/30.0);
            int[] offsets=(i==4)?new int[]{5,7,9}:(i==6)?new int[]{3,7,10}:(i==2)?new int[]{4,7,8}:new int[]{7};
            for(int off:offsets){
                int target=(from+off-1)%12;
                JSONObject a=new JSONObject(); a.put("planet",NAMES[i]); a.put("fromSign",SIGNS[from]); a.put("aspect",off);
                a.put("toSign",SIGNS[target]); aspects.put(a);
            }
        }
        out.put("grahaDrishti",aspects);
        JSONArray yogas=new JSONArray();
        int moonSign=(int)(positions[1]/30.0), jupiterSign=(int)(positions[4]/30.0);
        int moonDistance=(jupiterSign-moonSign+12)%12;
        if(moonDistance==0 || moonDistance==3 || moonDistance==6 || moonDistance==9) addYoga(yogas,"गजकेसरी योग","चन्द्रमा से गुरु केन्द्र में हैं","गुरु-चन्द्र संबंध से ज्ञान, प्रतिष्ठा और सहयोग के संकेत; बल और पाप प्रभाव भी देखें।");
        if((int)(positions[0]/30.0)==(int)(positions[3]/30.0)) addYoga(yogas,"बुधादित्य योग","सूर्य और बुध एक राशि में हैं","बुद्धि, अध्ययन और अभिव्यक्ति के संकेत; अस्त/दग्ध अवस्था तथा अंश दूरी जाँचें।");
        int marsHouse=((int)(positions[2]/30.0)-lagna+12)%12+1;
        if(marsHouse==1||marsHouse==2||marsHouse==4||marsHouse==7||marsHouse==8||marsHouse==12) addYoga(yogas,"मंगल दोष संकेत","मंगल लग्न से "+marsHouse+"वें भाव में है","यह प्रारम्भिक मंगल-दोष संकेत है; चन्द्र/शुक्र से स्थिति, दृष्टि, राशि और परिहार नियम जाँचे बिना अंतिम निर्णय न लें।");
        if((int)(positions[2]/30.0)==(int)(positions[6]/30.0)) addYoga(yogas,"मंगल-शनि युति","मंगल और शनि एक राशि में हैं","संयम, संघर्ष और कार्य-दबाव के संकेत; अंश दूरी, भाव और शुभ दृष्टि से फल बदलता है।");
        out.put("yogas",yogas);
        out.put("gocharMarriage",transits(birth,lat,lon,ayan,lagna,lagnesh,seventh,seventhLord,positions,moon,asc));
        return out;
    }

    private static JSONArray transits(Date birth,double lat,double lon,double ayan,int lagna,int lagnesh,int seventh,int seventhLord,double[] natal,double moon,double asc) throws Exception {
        JSONArray rows=new JSONArray();
        Calendar cal=Calendar.getInstance(TimeZone.getTimeZone("UTC"),Locale.US);
        cal.setTime(new Date()); cal.add(Calendar.MONTH,1); cal.set(Calendar.DAY_OF_MONTH,15);
        cal.set(Calendar.HOUR_OF_DAY,12); cal.set(Calendar.MINUTE,0); cal.set(Calendar.SECOND,0);
        for(int m=0;m<12;m++){
            Date date=cal.getTime();
            double jd=Ephemera.julianDates(date).getUt(), tt=Ephemera.utToTt(jd);
            double correction=Ephemera.ayanamsa(Ayanamsa.LAHIRI,tt)+Ephemera.nutation(tt).getLongitude();
            DashaState ds=dashaState(birth,moon,date,lagna,lagnesh,seventhLord,natal,asc);
            int mdIndex=planetIndex(ds.md), adIndex=planetIndex(ds.ad);
            Body[] bodies={Body.JUPITER,Body.SATURN,Body.MARS};
            String[] names={"गुरु","शनि","मंगल"};
            int[][] offsets={{5,7,9},{3,7,10},{4,7,8}};
            JSONArray transitList=new JSONArray();
            int score=0, count=0;
            boolean[] targetsHit=new boolean[7];
            int[] targetSigns={lagna,(lagna+6)%12,(int)(natal[lagnesh]/30.0),(int)(natal[seventhLord]/30.0),(int)(natal[5]/30.0),mdIndex<0?-1:(int)(natal[mdIndex]/30.0),adIndex<0?-1:(int)(natal[adIndex]/30.0)};
            String[] targetNames={"लग्न","सप्तम भाव","लग्नेश","सप्तमेश","शुक्र","महादशा स्वामी","अंतर्दशा स्वामी"};
            for(int i=0;i<3;i++){
                Position p=Ephemera.position(bodies[i],jd,true);
                int sign=(int)(norm(p.getLongitude()-correction)/30.0);
                JSONArray hits=new JSONArray();
                for(int t=0;t<targetSigns.length;t++){
                    if(targetSigns[t]<0) continue;
                    int distance=(targetSigns[t]-sign+12)%12+1;
                    boolean hit=false;
                    for(int off:offsets[i]) if(distance==off) hit=true;
                    if(hit){hits.put(targetNames[t]);targetsHit[t]=true;score++;}
                }
                JSONObject item=new JSONObject(); item.put("planet",names[i]); item.put("sign",SIGNS[sign]);
                item.put("retrograde",p.isRetrograde()); item.put("hits",hits); transitList.put(item);
            }
            for(boolean h:targetsHit) if(h) count++;
            JSONObject row=new JSONObject();
            row.put("month",new java.text.SimpleDateFormat("MMMM yyyy",Locale.ENGLISH).format(date));
            row.put("dateMillis",date.getTime()); row.put("transits",transitList);
            row.put("hitTargetCount",count); row.put("hitCount",score);
            row.put("marriageTransitSupport",count>=2);
            row.put("currentMahadasha",ds.md); row.put("currentAntardasha",ds.ad);
            row.put("dashaSupport",ds.support);
            row.put("marriageWindowCandidate",ds.support && count>=2);
            row.put("interpretation",row.getBoolean("marriageWindowCandidate")?"दशा और गोचर दोनों में संकेत; अन्य जन्मकुंडली/नवांश योग से पुष्टि करें":count>=2?"गोचर समर्थन है, दशा समर्थन अलग से आवश्यक":"संयुक्त गोचर समर्थन सीमित");
            rows.put(row);
            cal.add(Calendar.MONTH,1);
        }
        return rows;
    }

    private static int planetIndex(String name){
        for(int i=0;i<NAMES.length;i++) if(NAMES[i].equals(name)) return i;
        return -1;
    }

    private static void addYoga(JSONArray a,String name,String rule,String meaning) throws Exception {
        JSONObject x=new JSONObject(); x.put("name",name); x.put("rule",rule); x.put("meaning",meaning); a.put(x);
    }
    private static final class DashaState { String md,ad; boolean support; }
    private static DashaState dashaState(Date birth,double moon,Date now,int lagna,int lagnesh,int seventhLord,double[] natal,double asc){
        DashaState result=new DashaState(); result.md=""; result.ad=""; result.support=false;
        int n=(int)(norm(moon)/NAK_SPAN), start=n%9;
        double elapsed=(norm(moon)-n*NAK_SPAN)/NAK_SPAN;
        long cursor=birth.getTime()-(long)(YEARS[start]*elapsed*YEAR_DAYS*86400000.0);
        long nowMs=now.getTime();
        for(int k=0;k<18;k++){
            int md=(start+k)%9;
            long mdEnd=cursor+(long)(YEARS[md]*YEAR_DAYS*86400000.0);
            if(nowMs>=cursor && nowMs<mdEnd){
                result.md=LORD[md];
                long ac=cursor;
                for(int j=0;j<9;j++){
                    int ad=(md+j)%9;
                    long ae=ac+(long)(YEARS[md]*YEARS[ad]/120.0*YEAR_DAYS*86400000.0);
                    if(nowMs>=ac && nowMs<ae){ result.ad=LORD[ad]; break; }
                    ac=ae;
                }
                break;
            }
            cursor=mdEnd;
        }
        int[] relevant={lagnesh,seventhLord,5,SIGN_LORD[(lagna+1)%12],SIGN_LORD[(lagna+4)%12],SIGN_LORD[(lagna+10)%12]};
        int d9Lagna=(int)(norm(asc*9.0)/30.0);
        int d9SeventhLord=SIGN_LORD[(d9Lagna+6)%12];
        result.support=isRelevant(result.md,relevant,d9SeventhLord) || isRelevant(result.ad,relevant,d9SeventhLord);
        return result;
    }
    private static boolean isRelevant(String x,int[] relevant,int d9SeventhLord){
        if(x.equals("शुक्र") || x.equals(NAMES[d9SeventhLord])) return true;
        for(int lord:relevant) if(x.equals(NAMES[lord])) return true;
        return false;
    }
    static int navamsaSign(double longitude){
        double x=norm(longitude), inSign=x%30.0;
        int sign=(int)(x/30.0), division=(int)Math.floor(inSign/(30.0/9.0));
        return (sign*9+division)%12;
    }
    static int nakshatraIndex(double longitude){
        return Math.min(26,(int)Math.floor(norm(longitude)/NAK_SPAN));
    }
    static int nakshatraPada(double longitude){
        double x=norm(longitude);
        int n=nakshatraIndex(x);
        return Math.min(4,(int)Math.floor((x-n*NAK_SPAN)/(NAK_SPAN/4.0))+1);
    }
    static int houseFromLagna(int planetSign,int lagnaSign){
        return (planetSign-lagnaSign+12)%12+1;
    }
    static int vimshottariLordIndex(double moonLongitude){
        return nakshatraIndex(moonLongitude)%9;
    }
    static double norm(double x){x%=360.0;return x<0?x+360.0:x;}
}