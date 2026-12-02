package org.goonclient.goondebug.run;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FpsOracleTest {

    private static FpsOracle obviousRegression() {
        return FpsOracle.calibrate(
                List.of(180.0, 179.0, 181.0),
                List.of(120.0, 119.0, 121.0),
                0.5, 2.0, 2.0);
    }

    @Nested
    @DisplayName("with a clear regression")
    class ClearRegression {

        @Test
        @DisplayName("a healthy reading is GOOD and a degraded one is FAIL")
        void classifiesTheObviousCases() {
            FpsOracle oracle = obviousRegression();

            assertEquals(150.0, oracle.threshold(), 0.01,
                    "the cutoff should sit halfway between the two references");
            assertEquals(FpsOracle.Verdict.GOOD, oracle.judge(178.0));
            assertEquals(FpsOracle.Verdict.FAIL, oracle.judge(122.0));
        }

        @Test
        @DisplayName("a reading sitting on the threshold is refused, not guessed")
        void refusesToCallTheMiddle() {
            FpsOracle oracle = obviousRegression();

            assertEquals(FpsOracle.Verdict.AMBIGUOUS, oracle.judge(150.0));
            assertEquals(FpsOracle.Verdict.AMBIGUOUS, oracle.judge(oracle.threshold() + oracle.deadBand() / 2));
        }

        @Test
        @DisplayName("the search is worth running")
        void reportsSomethingToFind() {
            assertTrue(obviousRegression().hasDetectableRegression(5.0, 0.05));
        }
    }

    @Nested
    @DisplayName("when there is nothing to find")
    class NoRegression {

        @Test
        @DisplayName("a difference smaller than the machine's own noise is not a regression")
        void refusesToBisectNoise() {
            FpsOracle oracle = FpsOracle.calibrate(
                    List.of(140.0, 128.0, 147.0, 133.0),
                    List.of(138.0, 130.0, 141.0, 135.0),
                    0.5, 2.0, 2.0);

            assertFalse(oracle.hasDetectableRegression(5.0, 0.05),
                    "a gap inside the noise must not start a bisection");
        }

        @Test
        @DisplayName("a gap too small to matter is not worth blaming a mod for")
        void requiresAMeaningfulShare() {
            FpsOracle oracle = FpsOracle.calibrate(
                    List.of(300.0, 300.5, 299.5),
                    List.of(297.0, 297.5, 296.5),
                    0.5, 2.0, 2.0);

            assertFalse(oracle.hasDetectableRegression(5.0, 0.05),
                    "a 1% difference should not be pinned on a single mod");
        }
    }

    @Nested
    @DisplayName("threshold sensitivity")
    class Sensitivity {

        @Test
        @DisplayName("a lower threshold only blames mods responsible for most of the loss")
        void thresholdFractionMovesTheCutoff() {
            List<Double> baseline = List.of(200.0, 200.0, 200.0);
            List<Double> full = List.of(100.0, 100.0, 100.0);

            FpsOracle lenient = FpsOracle.calibrate(baseline, full, 0.25, 2.0, 2.0);
            FpsOracle strict = FpsOracle.calibrate(baseline, full, 0.75, 2.0, 2.0);

            assertEquals(125.0, lenient.threshold(), 0.01);
            assertEquals(175.0, strict.threshold(), 0.01);

            assertEquals(FpsOracle.Verdict.GOOD, lenient.judge(160.0));
            assertEquals(FpsOracle.Verdict.FAIL, strict.judge(160.0));
        }

        @Test
        @DisplayName("a noisy machine widens the ambiguous band instead of guessing more")
        void noiseWidensTheDeadBand() {
            FpsOracle steady = FpsOracle.calibrate(
                    List.of(200.0, 200.0, 200.0), List.of(100.0, 100.0, 100.0), 0.5, 2.0, 2.0);
            FpsOracle noisy = FpsOracle.calibrate(
                    List.of(180.0, 200.0, 220.0), List.of(100.0, 100.0, 100.0), 0.5, 2.0, 2.0);

            assertTrue(noisy.deadBand() > steady.deadBand(),
                    "more run-to-run variation must make the oracle more cautious, not less");
        }
    }

    @Nested
    @DisplayName("robustness to a single bad run")
    class Outliers {

        @Test
        @DisplayName("one pathological run does not destroy a clear result")
        void medianIgnoresTheOutlier() {
            List<Double> baseline = List.of(1637.5, 1641.5, 1639.0);
            List<Double> full = List.of(1242.1, 114.3, 1230.0, 1240.0);

            FpsOracle oracle = FpsOracle.calibrate(baseline, full, 0.5, 2.0, 2.0);

            assertEquals(1235.0, oracle.degradedFps(), 0.1,
                    "the median should sit with the three consistent runs, not be dragged down");
            assertTrue(oracle.hasDetectableRegression(5.0, 0.05),
                    "a 400 FPS regression must survive one bad run");
            assertEquals(FpsOracle.Verdict.FAIL, oracle.judge(1240.0));
            assertEquals(FpsOracle.Verdict.GOOD, oracle.judge(1638.0));
        }

        @Test
        @DisplayName("the same data with a mean would have been unusable")
        void demonstratesWhyTheMeanFails() {
            List<Double> full = List.of(1242.1, 114.3);
            assertEquals(678.2, FpsOracle.mean(full), 0.5);
            assertTrue(FpsOracle.stdDev(full) > 700);
            assertTrue(FpsOracle.instability(full) > 0.25,
                    "this disagreement must be recognised as unstable");
        }

        @Test
        @DisplayName("consistent runs are not flagged as unstable")
        void steadyRunsAreAccepted() {
            assertTrue(FpsOracle.instability(List.of(1637.5, 1641.5)) < 0.25);
        }

        @Test
        @DisplayName("the median of an even number of samples is the midpoint")
        void medianHandlesEvenCounts() {
            assertEquals(150.0, FpsOracle.median(List.of(100.0, 200.0)), 0.001);
            assertEquals(200.0, FpsOracle.median(List.of(100.0, 200.0, 300.0)), 0.001);
        }
    }

    @Test
    @DisplayName("a single calibration sample still yields a usable dead band")
    void survivesASingleSample() {
        FpsOracle oracle = FpsOracle.calibrate(
                List.of(200.0), List.of(100.0), 0.5, 2.0, 2.0);

        assertTrue(oracle.deadBand() > 0, "there must always be some room for doubt");
        assertEquals(FpsOracle.Verdict.FAIL, oracle.judge(100.0));
        assertEquals(FpsOracle.Verdict.GOOD, oracle.judge(200.0));
    }
}
