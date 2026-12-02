package org.goonclient.goondebug.util;

public interface Progress {

    Progress NONE = new Progress() {
    };

    default void phase(String name) {
    }

    default void detail(String text) {
    }

    default void runs(int completed, int estimated) {
    }

    default void currentRun(long elapsedSeconds, long budgetSeconds) {
    }
}
