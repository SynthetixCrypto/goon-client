package org.goonclient.crashpatch.hooks;

public interface CrashReportHook {
    String crashpatch$getSuspectedMod();

    default String getSuspectedMod() {
        return crashpatch$getSuspectedMod();
    }
}
