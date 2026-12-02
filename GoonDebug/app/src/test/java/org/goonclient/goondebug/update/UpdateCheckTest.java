package org.goonclient.goondebug.update;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UpdateCheckTest {

    private static String release(String tag, boolean prerelease, boolean draft) {
        return """
                {"tag_name": "%s", "prerelease": %s, "draft": %s,
                 "html_url": "https://github.com/Polyfrost/PolyDebug/releases/tag/%s"}"""
                .formatted(tag, prerelease, draft, tag);
    }

    private static String releases(String... entries) {
        return "[" + String.join(",", entries) + "]";
    }

    private static Optional<UpdateCheck.Available> check(String current, String json) {
        return UpdateCheck.newest(json, Version.parse(current));
    }

    @Nested
    @DisplayName("when comparing tags")
    class Comparing {

        @Test
        @DisplayName("a higher patch is newer")
        void higherPatchIsNewer() {
            assertTrue(Version.parse("1.0.2").compareTo(Version.parse("1.0.1")) > 0);
        }

        @Test
        @DisplayName("10 sorts above 9 rather than below it")
        void comparesNumbersNotText() {
            assertTrue(Version.parse("1.10.0").compareTo(Version.parse("1.9.0")) > 0);
        }

        @Test
        @DisplayName("a leading v is ignored")
        void ignoresTheVeePrefix() {
            assertEquals(Version.parse("1.0.2"), Version.parse("v1.0.2"));
        }

        @Test
        @DisplayName("1.0 and 1.0.0 are the same release")
        void trailingZeroesDoNotMatter() {
            assertEquals(Version.parse("1.0"), Version.parse("1.0.0"));
            assertEquals(Version.parse("1.0").hashCode(), Version.parse("1.0.0").hashCode());
        }

        @Test
        @DisplayName("a pre-release sorts below the release it leads up to")
        void preReleaseIsOlderThanItsRelease() {
            assertTrue(Version.parse("1.1.0-rc.1").compareTo(Version.parse("1.1.0")) < 0);
            assertTrue(Version.parse("1.1.0-rc.2").compareTo(Version.parse("1.1.0-rc.1")) > 0);
            assertTrue(Version.parse("1.1.0-rc.1").isPreRelease());
        }

        @Test
        @DisplayName("build metadata is not part of the comparison")
        void buildMetadataIsIgnored() {
            assertEquals(Version.parse("1.0.2"), Version.parse("1.0.2+build.7"));
        }

        @Test
        @DisplayName("a tag with no numbers in it is not a version")
        void refusesTagsWithoutNumbers() {
            assertNull(Version.parse("nightly"));
            assertNull(Version.parse(""));
            assertNull(Version.parse(null));
        }
    }

    @Nested
    @DisplayName("when reading the release list")
    class ReadingReleases {

        @Test
        @DisplayName("a newer release is reported with its page")
        void reportsANewerRelease() {
            Optional<UpdateCheck.Available> update =
                    check("1.0.1", releases(release("1.0.2", false, false), release("1.0.1", false, false)));
            assertTrue(update.isPresent());
            assertEquals("1.0.2", update.get().version());
            assertEquals("https://github.com/Polyfrost/PolyDebug/releases/tag/1.0.2", update.get().url());
        }

        @Test
        @DisplayName("the newest is found even when the list is out of order")
        void picksTheHighestNotTheFirst() {
            Optional<UpdateCheck.Available> update = check("1.0.1", releases(
                    release("1.0.0", false, false),
                    release("1.2.0", false, false),
                    release("1.1.0", false, false)));
            assertEquals("1.2.0", update.orElseThrow().version());
        }

        @Test
        @DisplayName("running the newest release reports nothing")
        void saysNothingWhenAlreadyCurrent() {
            assertTrue(check("1.0.2", releases(release("1.0.2", false, false))).isEmpty());
        }

        @Test
        @DisplayName("a build ahead of every release reports nothing")
        void saysNothingWhenAheadOfTheReleases() {
            assertTrue(check("1.1.0", releases(release("1.0.2", false, false))).isEmpty());
        }

        @Test
        @DisplayName("pre-releases and drafts are never offered")
        void skipsPreReleasesAndDrafts() {
            assertTrue(check("1.0.2", releases(
                    release("1.1.0-rc.1", true, false),
                    release("2.0.0", false, true))).isEmpty());
        }

        @Test
        @DisplayName("a release tagged as final but numbered as a pre-release is still skipped")
        void skipsPreReleaseTagsMarkedAsFinal() {
            assertTrue(check("1.0.2", releases(release("1.1.0-beta.1", false, false))).isEmpty());
        }

        @Test
        @DisplayName("tags that do not name versions are ignored")
        void ignoresUnparseableTags() {
            assertTrue(check("1.0.2", releases(release("nightly", false, false))).isEmpty());
        }

        @Test
        @DisplayName("an empty release list reports nothing")
        void handlesAnEmptyList() {
            assertTrue(check("1.0.2", "[]").isEmpty());
        }
    }

    @Nested
    @DisplayName("when the check cannot be done")
    class Failing {

        @Test
        @DisplayName("an unreadable running version stops the check instead of crashing")
        void unknownRunningVersionIsQuiet() {
            assertTrue(UpdateCheck.check("not-a-version").isEmpty());
        }

        @Test
        @DisplayName("the releases page is always somewhere to send people")
        void hasAFallbackPage() {
            assertNotNull(UpdateCheck.RELEASES_PAGE);
            assertFalse(UpdateCheck.RELEASES_PAGE.isBlank());
        }
    }
}
