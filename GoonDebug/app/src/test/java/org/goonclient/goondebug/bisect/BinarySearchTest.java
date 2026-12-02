package org.goonclient.goondebug.bisect;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BinarySearchTest {

    private static List<String> mods(int count) {
        List<String> mods = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            mods.add(String.format("mod%03d", i));
        }
        return mods;
    }

    private static BinarySearch run(List<String> candidates, String culprit) {
        BinarySearch search = new BinarySearch(candidates);
        BinarySearch.Plan plan;
        while ((plan = search.next()) != null) {
            search.record(plan.modIds().contains(culprit) ? TestOutcome.FAIL : TestOutcome.GOOD);
        }
        return search;
    }

    @Nested
    @DisplayName("with a mod that is slow on its own")
    class OneCulprit {

        @Test
        @DisplayName("it is found wherever it sits in the list")
        void findsItAnywhere() {
            List<String> candidates = mods(16);
            for (String culprit : candidates) {
                BinarySearch search = run(candidates, culprit);
                assertEquals(BinarySearch.Outcome.FOUND, search.outcome());
                assertEquals(culprit, search.culprit());
                assertTrue(search.culpritAloneReproduces());
            }
        }

        @Test
        @DisplayName("128 mods cost eight launches, not 128")
        void halvingIsWhatMakesThisFeasible() {
            BinarySearch search = run(mods(128), "mod077");

            assertEquals("mod077", search.culprit());
            assertEquals(8, search.testsRun());
            assertTrue(search.testsRun() <= search.estimatedTests(),
                    "the forecast the user is shown must not be beaten by reality");
        }

        @Test
        @DisplayName("cleared mods stay enabled, so the suspect is measured in a real pack")
        void clearedModsStayOn() {
            BinarySearch search = new BinarySearch(mods(8));

            BinarySearch.Plan first = search.next();
            search.record(TestOutcome.GOOD);
            BinarySearch.Plan second = search.next();

            assertTrue(second.modIds().containsAll(first.modIds()),
                    "a half measured healthy is kept on rather than dropped");
        }
    }

    @Nested
    @DisplayName("with a mod that only misbehaves in company")
    class OnlyInCombination {

        @Test
        @DisplayName("it is still named, and the report is told it was fine alone")
        void namedButQualified() {
            BinarySearch search = new BinarySearch(mods(8));
            BinarySearch.Plan plan;
            while ((plan = search.next()) != null) {
                if (plan.kind() == BinarySearch.Kind.VERIFICATION) {
                    search.record(TestOutcome.GOOD);
                } else {
                    search.record(plan.modIds().contains("mod005")
                            ? TestOutcome.FAIL : TestOutcome.GOOD);
                }
            }

            assertEquals("mod005", search.culprit());
            assertFalse(search.culpritAloneReproduces());
        }
    }

    @Nested
    @DisplayName("when a run measures nothing")
    class Unmeasurable {

        @Test
        @DisplayName("the other half answers the same question from the other side")
        void fallsBackToTheComplement() {
            BinarySearch search = new BinarySearch(mods(8));

            Set<String> firstHalf = search.next().modIds();
            search.record(TestOutcome.INDETERMINATE);

            BinarySearch.Plan complement = search.next();
            assertEquals(BinarySearch.Kind.OTHER_HALF, complement.kind());
            for (String modId : complement.modIds()) {
                assertFalse(firstHalf.contains(modId),
                        "the complement must not repeat the half that could not be measured");
            }

            search.record(TestOutcome.GOOD);
            assertFalse(search.isFinished());
            assertTrue(firstHalf.containsAll(search.candidates()));
        }

        @Test
        @DisplayName("two unreadable halves stop the search rather than guess")
        void bothHalvesUnreadable() {
            BinarySearch search = new BinarySearch(mods(8));
            search.next();
            search.record(TestOutcome.INDETERMINATE);
            search.next();
            search.record(TestOutcome.INDETERMINATE);

            assertEquals(BinarySearch.Outcome.UNMEASURABLE, search.outcome());
            assertNull(search.culprit(), "nothing may be blamed on two failed measurements");
            assertNull(search.next(), "a stopped search plans no further tests");
        }
    }

    @Nested
    @DisplayName("when nothing reproduces the loss")
    class NothingFound {

        @Test
        @DisplayName("no mod is named")
        void noCulprit() {
            BinarySearch search = new BinarySearch(mods(8));
            BinarySearch.Plan plan;
            while ((plan = search.next()) != null) {
                search.record(TestOutcome.GOOD);
            }

            assertEquals(BinarySearch.Outcome.NOTHING_FOUND, search.outcome());
            assertNull(search.culprit(), "a search that never saw a degraded reading blames nobody");
        }
    }
}
