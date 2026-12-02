package org.goonclient.goondebug;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigTest {

    private static Config.BadOption reject(String... args) {
        return assertThrows(Config.BadOption.class, () -> Config.parse(args));
    }

    @Nested
    @DisplayName("when the user mistypes something")
    class BadInput {

        @Test
        @DisplayName("a near-miss option name suggests the one that was meant")
        void suggestsTheNearestOption() {
            assertTrue(reject("--meassure", "90").getMessage().contains("Did you mean --measure?"));
        }

        @Test
        @DisplayName("a value that is not a number names the option it belongs to")
        void namesTheOptionInNumberErrors() {
            String message = reject("--measure", "ninety").getMessage();
            assertTrue(message.contains("--measure"), message);
            assertTrue(message.contains("ninety"), message);
        }

        @Test
        @DisplayName("an option at the end of the line asks for its value instead of crashing")
        void missingValueIsExplained() {
            assertTrue(reject("--measure").getMessage().contains("needs a value"));
        }

        @Test
        @DisplayName("an option followed by another option is a missing value, not a value")
        void anOptionIsNotAValue() {
            assertTrue(reject("--measure", "--verbose").getMessage().contains("needs a value"));
        }

        @Test
        @DisplayName("a resolution that is not WxH says what one looks like")
        void resolutionMustBeTwoNumbers() {
            assertTrue(reject("--resolution", "1280").getMessage().contains("1280x720"));
        }
    }

    @Nested
    @DisplayName("settings that could not produce a meaningful search")
    class Validation {

        @Test
        @DisplayName("a threshold outside 0..1 is refused")
        void thresholdIsAFraction() {
            assertTrue(reject("--threshold", "5").getMessage().contains("between 0 and 1"));
        }

        @Test
        @DisplayName("a measurement window too short to describe a frame rate is refused")
        void windowMustBeLongEnough() {
            assertTrue(reject("--measure", "5").getMessage().contains("at least 10 seconds"));
        }

        @Test
        @DisplayName("measuring in two places at once is refused")
        void oneMeasurementLocation() {
            assertTrue(reject("--server", "example.com", "--copy-world", "/tmp")
                    .getMessage().contains("pick one"));
        }
    }

    @Nested
    @DisplayName("the shapes an option can be written in")
    class Forms {

        @Test
        @DisplayName("--option=value works as well as --option value")
        void equalsFormIsAccepted() {
            assertEquals(120, Config.parse(new String[] {"--measure=120"}).measureSeconds);
        }

        @Test
        @DisplayName("a URL keeps the = signs in its query string")
        void onlyTheFirstEqualsSplits() {
            Config config = Config.parse(new String[] {"--base-url=https://x/y?a=b"});
            assertEquals("https://x/y?a=b", config.baseUrl);
        }
    }

    @Nested
    @DisplayName("the performance bundle")
    class Performance {

        @Test
        @DisplayName("is installed whatever else was asked for, because it is the baseline")
        void performanceIsAlwaysInstalled() {
            Config config = Config.parse(new String[] {"--bundles", "qol,hud"});
            assertTrue(config.bundles.contains(Config.PERFORMANCE_BUNDLE),
                    "every run is compared against the performance mods, so they must be there");
        }

        @Test
        @DisplayName("is not part of the search space")
        void performanceIsNeverSearched() {
            Config config = Config.parse(new String[] {"--bundles", "performance,qol"});
            assertEquals(List.of("qol"), config.searchedBundles());
        }

        @Test
        @DisplayName("on its own leaves nothing to search, and says so")
        void performanceAloneIsRejected() {
            assertTrue(reject("--bundles", "performance").getMessage().contains("no mods left"));
        }
    }

    @Nested
    @DisplayName("the benchmark world")
    class World {

        @Test
        @DisplayName("a numeric seed is used as given")
        void numericSeed() {
            assertEquals(42L, Config.parse(new String[] {"--seed", "42"}).worldSeed);
        }

        @Test
        @DisplayName("a worded seed is turned into a number rather than refused")
        void wordedSeed() {
            assertEquals("glacier".hashCode(), Config.parse(new String[] {"--seed", "glacier"}).worldSeed);
        }
    }
}
