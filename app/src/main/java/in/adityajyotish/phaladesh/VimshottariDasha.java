package in.adityajyotish.phaladesh;

/**
 * Vimshottari dasha calculations from the sidereal longitude of the Moon.
 * The longitude must be supplied by a verified ephemeris calculation.
 */
public final class VimshottariDasha {
    private VimshottariDasha() {}

    public static final double NAKSHATRA_SPAN = 13.333333333333334;
    public static final double TOTAL_DASHA_YEARS = 120.0;

    private static final String[] LORDS = {
        "केतु", "शुक्र", "सूर्य", "चन्द्र", "मंगल",
        "राहु", "गुरु", "शनि", "बुध"
    };
    private static final int[] YEARS = {7, 20, 6, 10, 7, 18, 16, 19, 17};
    private static final String[] NAKSHATRAS = {
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा",
        "पुनर्वसु", "पुष्य", "आश्लेषा", "मघा", "पूर्वा फाल्गुनी",
        "उत्तरा फाल्गुनी", "हस्त", "चित्रा", "स्वाती", "विशाखा",
        "अनुराधा", "ज्येष्ठा", "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा",
        "श्रवण", "धनिष्ठा", "शतभिषा", "पूर्वाभाद्रपद", "उत्तराभाद्रपद",
        "रेवती"
    };

    public static Result fromMoonLongitude(double siderealLongitude) {
        if (Double.isNaN(siderealLongitude) || Double.isInfinite(siderealLongitude)) {
            throw new IllegalArgumentException("चन्द्रमा की निरयन longitude मान्य नहीं है।");
        }
        double longitude = ((siderealLongitude % 360.0) + 360.0) % 360.0;
        int nakIndex = (int) Math.floor(longitude / NAKSHATRA_SPAN);
        double withinNakshatra = longitude - nakIndex * NAKSHATRA_SPAN;
        double traversed = withinNakshatra / NAKSHATRA_SPAN;
        int lordIndex = nakIndex % LORDS.length;
        double balance = YEARS[lordIndex] * (1.0 - traversed);
        return new Result(
            NAKSHATRAS[nakIndex],
            LORDS[lordIndex],
            YEARS[lordIndex],
            traversed,
            balance,
            nakIndex
        );
    }

    public static final class Result {
        public final String nakshatra;
        public final String birthDashaLord;
        public final int fullDashaYears;
        public final double nakshatraProgress;
        public final double balanceYears;
        public final int nakshatraNumber;

        private Result(String nakshatra, String lord, int years,
                       double progress, double balance, int number) {
            this.nakshatra = nakshatra;
            this.birthDashaLord = lord;
            this.fullDashaYears = years;
            this.nakshatraProgress = progress;
            this.balanceYears = balance;
            this.nakshatraNumber = number + 1;
        }
    }
}
