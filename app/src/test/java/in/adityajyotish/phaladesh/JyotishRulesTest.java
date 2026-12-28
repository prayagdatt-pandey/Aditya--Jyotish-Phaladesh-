package in.adityajyotish.phaladesh;

import org.junit.Test;
import static org.junit.Assert.*;

public class JyotishRulesTest {
    private static final double EPS = 0.000001;

    @Test public void navamsaStartsAtAriesForAriesFirstPada() {
        assertEquals(0, AdvancedJyotish.navamsaSign(0.0));
        assertEquals(0, AdvancedJyotish.navamsaSign(3.0 + 19.0/60.0));
        assertEquals(1, AdvancedJyotish.navamsaSign(3.0 + 20.0/60.0));
    }

    @Test public void navamsaAdvancesByNineSignsPerRashi() {
        assertEquals(9, AdvancedJyotish.navamsaSign(30.0));
        assertEquals(6, AdvancedJyotish.navamsaSign(60.0));
        assertEquals(3, AdvancedJyotish.navamsaSign(90.0));
    }

    @Test public void nakshatraAndPadaBoundariesAreCorrect() {
        assertEquals(0, AdvancedJyotish.nakshatraIndex(0.0));
        assertEquals(1, AdvancedJyotish.nakshatraIndex(13.0 + 20.0/60.0));
        assertEquals(1, AdvancedJyotish.nakshatraPada(3.0 + 20.0/60.0));
        assertEquals(2, AdvancedJyotish.nakshatraPada(6.0 + 40.0/60.0));
        assertEquals(4, AdvancedJyotish.nakshatraPada(13.0 + 19.0/60.0));
    }

    @Test public void houseCountingIsInclusiveOfFirstHouse() {
        assertEquals(1, AdvancedJyotish.houseFromLagna(0, 0));
        assertEquals(2, AdvancedJyotish.houseFromLagna(0, 11));
        assertEquals(7, AdvancedJyotish.houseFromLagna(6, 0));
    }

    @Test public void vimshottariSequenceStartsWithKetuAtAshwini() {
        assertEquals(0, AdvancedJyotish.vimshottariLordIndex(0.0));
        assertEquals(1, AdvancedJyotish.vimshottariLordIndex(13.0 + 20.0/60.0));
        assertEquals(8, AdvancedJyotish.vimshottariLordIndex(120.0));
    }

    @Test public void longitudeNormalizationHandlesNegativeValues() {
        assertEquals(359.0, AdvancedJyotish.norm(-1.0), EPS);
        assertEquals(0.0, AdvancedJyotish.norm(360.0), EPS);
    }
}
