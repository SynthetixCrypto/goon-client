package org.goonclient.goonconfig.internal.ui.search;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchMatchesTest {
    @Test
    void fuzzyMatchesCamelCaseWords() {
        assertTrue(DefaultSearchProviderKt.searchMatches("GoonNametag", "nametags", 2));
        assertTrue(DefaultSearchProviderKt.searchMatches("GoonNametag", "nametag", 2));
        assertTrue(DefaultSearchProviderKt.searchMatches("My GoonNametag Settings", "goonnametags", 2));
        assertFalse(DefaultSearchProviderKt.searchMatches("GoonNametag", "sprint", 2));
        assertTrue(DefaultSearchProviderKt.searchMatches("FPSCounter", "countr", 2));
        assertFalse(DefaultSearchProviderKt.searchMatches("GoonNametag", "play", 2));
        assertFalse(DefaultSearchProviderKt.searchMatches("FPSCounter", "fly", 2));
    }
}
