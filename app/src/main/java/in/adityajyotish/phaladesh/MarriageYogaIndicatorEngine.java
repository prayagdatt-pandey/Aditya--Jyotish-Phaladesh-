package in.adityajyotish.phaladesh;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Marriage Yoga Indicator Engine.
 *
 * Pure Java, Android API-independent rule evaluator. It consumes already
 * calculated sidereal chart/dasha/transit facts; it does NOT calculate
 * planetary positions, Vimshottari dates, or exact marriage dates.
 *
 * Score is a transparent rule-strength index (0..100), NOT a statistical
 * probability of marriage.
 */
public final class MarriageYogaIndicatorEngine {
    private MarriageYogaIndicatorEngine() {}

    public enum Planet {
        SUN, MOON, MARS, MERCURY, JUPITER, VENUS, SATURN, RAHU, KETU
    }

    public static final class Input {
        /** Planets occupying the 7th house in D1. */
        public final Set<Planet> planetsInSeventh;
        public final Planet lagnaLord;
        public final Planet fifthLord;
        public final Planet seventhLord;
        public final Planet ninthLord;
        /** Lord of the Navamsha sign occupied by the 7th lord. */
        public final Planet seventhLordNavamshaSignLord;
        /** Lord of the D1 sign occupied by the 7th lord. */
        public final Planet seventhLordSignLord;
        /** Current Antardasha lord. Any planet is accepted. */
        public final Planet antardashaLord;

        /** Transit contacts must be computed by the transit layer. */
        public final boolean saturnAffectsLagna;
        public final boolean saturnAffectsLagnaLord;
        public final boolean saturnAffectsSeventh;
        public final boolean saturnAffectsSeventhLord;
        public final boolean saturnAffectsVenus;

        public final boolean jupiterAffectsLagna;
        public final boolean jupiterAffectsLagnaLord;
        public final boolean jupiterAffectsSeventh;
        public final boolean jupiterAffectsSeventhLord;
        public final boolean jupiterAffectsVenus;

        public final boolean marsAffectsLagna;
        public final boolean marsAffectsLagnaLord;
        public final boolean marsAffectsSeventh;
        public final boolean marsAffectsSeventhLord;
        public final boolean marsAffectsVenus;

        /** Delay indicators supplied by the chart-analysis layer. */
        public final boolean saturnInSeventh;
        public final boolean jupiterInSeventh;
        public final boolean rahuInSeventh;
        public final boolean ketuInSeventh;
        public final boolean retrogradePlanetInSeventh;
        public final boolean seventhLordDebilitated;
        public final boolean seventhLordAfflicted;

        private Input(Builder b) {
            planetsInSeventh = Collections.unmodifiableSet(new LinkedHashSet<>(b.planetsInSeventh));
            lagnaLord = b.lagnaLord;
            fifthLord = b.fifthLord;
            seventhLord = b.seventhLord;
            ninthLord = b.ninthLord;
            seventhLordNavamshaSignLord = b.seventhLordNavamshaSignLord;
            seventhLordSignLord = b.seventhLordSignLord;
            antardashaLord = b.antardashaLord;
            saturnAffectsLagna = b.sa[0]; saturnAffectsLagnaLord = b.sa[1];
            saturnAffectsSeventh = b.sa[2]; saturnAffectsSeventhLord = b.sa[3];
            saturnAffectsVenus = b.sa[4];
            jupiterAffectsLagna = b.ja[0]; jupiterAffectsLagnaLord = b.ja[1];
            jupiterAffectsSeventh = b.ja[2]; jupiterAffectsSeventhLord = b.ja[3];
            jupiterAffectsVenus = b.ja[4];
            marsAffectsLagna = b.ma[0]; marsAffectsLagnaLord = b.ma[1];
            marsAffectsSeventh = b.ma[2]; marsAffectsSeventhLord = b.ma[3];
            marsAffectsVenus = b.ma[4];
            saturnInSeventh = b.saturnInSeventh;
            jupiterInSeventh = b.jupiterInSeventh;
            rahuInSeventh = b.rahuInSeventh;
            ketuInSeventh = b.ketuInSeventh;
            retrogradePlanetInSeventh = b.retrogradePlanetInSeventh;
            seventhLordDebilitated = b.seventhLordDebilitated;
            seventhLordAfflicted = b.seventhLordAfflicted;
        }
    }

    public static final class Builder {
        private final Set<Planet> planetsInSeventh = new LinkedHashSet<>();
        private Planet lagnaLord, fifthLord, seventhLord, ninthLord;
        private Planet seventhLordNavamshaSignLord, seventhLordSignLord, antardashaLord;
        private final boolean[] sa = new boolean[5], ja = new boolean[5], ma = new boolean[5];
        private boolean saturnInSeventh, jupiterInSeventh, rahuInSeventh, ketuInSeventh;
        private boolean retrogradePlanetInSeventh, seventhLordDebilitated, seventhLordAfflicted;

        public Builder planetInSeventh(Planet p) { if (p != null) planetsInSeventh.add(p); return this; }
        public Builder lagnaLord(Planet p) { lagnaLord = p; return this; }
        public Builder fifthLord(Planet p) { fifthLord = p; return this; }
        public Builder seventhLord(Planet p) { seventhLord = p; return this; }
        public Builder ninthLord(Planet p) { ninthLord = p; return this; }
        public Builder seventhLordNavamshaSignLord(Planet p) { seventhLordNavamshaSignLord = p; return this; }
        public Builder seventhLordSignLord(Planet p) { seventhLordSignLord = p; return this; }
        public Builder antardashaLord(Planet p) { antardashaLord = p; return this; }

        // Index order: Lagna, Lagna lord, 7th house, 7th lord, Venus.
        public Builder saturnTransit(boolean... v) { copyFive(sa, v); return this; }
        public Builder jupiterTransit(boolean... v) { copyFive(ja, v); return this; }
        public Builder marsTransit(boolean... v) { copyFive(ma, v); return this; }
        private void copyFive(boolean[] dst, boolean[] src) {
            if (src == null || src.length != 5) throw new IllegalArgumentException("Exactly 5 transit flags required");
            System.arraycopy(src, 0, dst, 0, 5);
        }

        public Builder delayFactors(boolean saturn, boolean jupiter, boolean rahu, boolean ketu,
                                    boolean retrograde, boolean debilitatedSeventhLord,
                                    boolean afflictedSeventhLord) {
            saturnInSeventh = saturn; jupiterInSeventh = jupiter;
            rahuInSeventh = rahu; ketuInSeventh = ketu;
            retrogradePlanetInSeventh = retrograde;
            seventhLordDebilitated = debilitatedSeventhLord;
            seventhLordAfflicted = afflictedSeventhLord;
            return this;
        }
        public Input build() { return new Input(this); }
    }

    public static final class Result {
        public final int strengthIndex;
        public final int delayIndex;
        public final int transitHits;
        public final boolean dashaSupport;
        public final boolean strongTransitSupport;
        public final List<String> marriageFactors;
        public final List<String> delayReasons;
        public final String assessment;

        private Result(int strength, int delay, int hits, boolean dasha, boolean transit,
                       List<String> factors, List<String> reasons, String assessment) {
            strengthIndex = strength; delayIndex = delay; transitHits = hits;
            dashaSupport = dasha; strongTransitSupport = transit;
            marriageFactors = Collections.unmodifiableList(factors);
            delayReasons = Collections.unmodifiableList(reasons);
            this.assessment = assessment;
        }
    }

    public static Result evaluate(Input in) {
        if (in == null) throw new IllegalArgumentException("Input is required");
        Set<Planet> marriagePlanets = new LinkedHashSet<>();
        marriagePlanets.addAll(in.planetsInSeventh);
        add(marriagePlanets, in.lagnaLord, in.fifthLord, in.seventhLord, in.ninthLord,
                in.seventhLordNavamshaSignLord, in.seventhLordSignLord,
                Planet.VENUS, Planet.JUPITER, Planet.RAHU, Planet.KETU);

        List<String> factors = new ArrayList<>();
        int strength = 0;
        if (!in.planetsInSeventh.isEmpty()) { strength += 10; factors.add("सप्तम भाव में ग्रह स्थित हैं"); }
        if (in.lagnaLord != null) { strength += 5; factors.add("लग्नेश की पहचान की गई"); }
        if (in.fifthLord != null) { strength += 5; factors.add("पंचमेश की पहचान की गई"); }
        if (in.seventhLord != null) { strength += 10; factors.add("सप्तमेश की पहचान की गई"); }
        if (in.ninthLord != null) { strength += 5; factors.add("नवमेश की पहचान की गई"); }
        if (in.seventhLordNavamshaSignLord != null) { strength += 5; factors.add("सप्तमेश नवमांश राशि स्वामी की पहचान की गई"); }
        if (in.seventhLordSignLord != null) { strength += 5; factors.add("सप्तमेश राशि स्वामी की पहचान की गई"); }

        boolean dasha = in.antardashaLord != null && marriagePlanets.contains(in.antardashaLord);
        if (dasha) { strength += 15; factors.add("अंतर्दशा स्वामी विवाह-सूचक ग्रहों में शामिल है"); }
        else if (in.antardashaLord != null) factors.add("अंतर्दशा स्वामी सूचीबद्ध विवाह-सूचक ग्रहों में नहीं है; इसे अकेले निषेध नहीं माना गया");

        int hits = count(in.saturnAffectsLagna, in.saturnAffectsLagnaLord, in.saturnAffectsSeventh,
                in.saturnAffectsSeventhLord, in.saturnAffectsVenus)
                + count(in.jupiterAffectsLagna, in.jupiterAffectsLagnaLord, in.jupiterAffectsSeventh,
                in.jupiterAffectsSeventhLord, in.jupiterAffectsVenus)
                + count(in.marsAffectsLagna, in.marsAffectsLagnaLord, in.marsAffectsSeventh,
                in.marsAffectsSeventhLord, in.marsAffectsVenus);
        boolean transit = hits >= 2;
        strength += Math.min(30, hits * 3);
        if (transit) factors.add("शनि, गुरु और मंगल के गोचर से " + hits + " लक्षित प्रभाव दर्ज हैं");
        else factors.add("गोचर समर्थन अभी सीमित है (" + hits + " लक्षित प्रभाव)");

        List<String> delays = new ArrayList<>();
        int delay = 0;
        if (in.saturnInSeventh) { delay += 20; delays.add("सप्तम भाव में शनि"); }
        if (in.jupiterInSeventh) { delay += 5; delays.add("सप्तम भाव में गुरु: परिणाम मिश्रित हो सकता है"); }
        if (in.rahuInSeventh) { delay += 15; delays.add("सप्तम भाव में राहु"); }
        if (in.ketuInSeventh) { delay += 15; delays.add("सप्तम भाव में केतु"); }
        if (in.retrogradePlanetInSeventh) { delay += 10; delays.add("सप्तम भाव में वक्री ग्रह"); }
        if (in.seventhLordDebilitated) { delay += 20; delays.add("सप्तमेश नीच राशि में"); }
        if (in.seventhLordAfflicted) { delay += 15; delays.add("सप्तमेश पर अशुभ प्रभाव"); }

        strength = Math.min(100, strength);
        delay = Math.min(100, delay);
        String assessment;
        if (strength >= 65 && transit && dasha) assessment = "विवाह के लिए प्रबल ज्योतिषीय संकेत; दशा और गोचर की अवधि को दिन-स्तर पर जाँचना शेष है।";
        else if (strength >= 40) assessment = "विवाह के मध्यम संकेत; अनुकूल दशा-गोचर के संयुक्त समय की आगे जाँच आवश्यक है।";
        else assessment = "विवाह संकेतों का समर्थन अभी सीमित है; पूर्ण कुंडली, दशा और गोचर सत्यापन आवश्यक है।";
        if (delay >= 40) assessment += " विलंब-सूचक कारक भी उल्लेखनीय हैं।";
        if (delays.isEmpty()) delays.add("दिए गए इनपुट में कोई निर्दिष्ट विलंब कारक दर्ज नहीं है");
        return new Result(strength, delay, hits, dasha, transit, factors, delays, assessment);
    }

    private static void add(Set<Planet> set, Planet... planets) {
        for (Planet p : planets) if (p != null) set.add(p);
    }
    private static int count(boolean... flags) {
        int n = 0; for (boolean flag : flags) if (flag) n++; return n;
    }
}
