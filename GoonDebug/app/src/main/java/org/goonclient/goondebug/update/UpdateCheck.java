package org.goonclient.goondebug.update;

import org.goonclient.goondebug.util.Http;
import org.goonclient.goondebug.util.Json;
import org.goonclient.goondebug.util.Log;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

public final class UpdateCheck {

    public static final String RELEASES_PAGE = "https://github.com/Polyfrost/PolyDebug/releases";

    private static final String RELEASES_API =
            "https://api.github.com/repos/Polyfrost/PolyDebug/releases?per_page=20";

    private static final Duration TIMEOUT = Duration.ofSeconds(6);

    public record Available(String version, String url) {
    }

    public static Optional<Available> check(String currentVersion) {
        Version current = Version.parse(currentVersion);
        if (current == null) {
            Log.debug("update check skipped: cannot read the running version '" + currentVersion + "'");
            return Optional.empty();
        }
        try {
            return newest(Http.getStringOnce(RELEASES_API, TIMEOUT, "application/vnd.github+json"), current);
        } catch (IOException | RuntimeException e) {
            Log.debug("update check failed: " + e);
            return Optional.empty();
        }
    }

    public static void checkInBackground(String currentVersion, Consumer<Available> onUpdate) {
        Thread thread = new Thread(() -> check(currentVersion).ifPresent(onUpdate), "goondebug-update-check");
        thread.setDaemon(true);
        thread.start();
    }

    static Optional<Available> newest(String releasesJson, Version current) {
        Version best = null;
        String bestUrl = null;

        for (Object entry : Json.asArray(Json.parse(releasesJson))) {
            Map<String, Object> release = Json.asObject(entry);
            if (Json.asBoolean(release.get("draft"), false) || Json.asBoolean(release.get("prerelease"), false)) {
                continue;
            }
            Version tagged = Version.parse(Json.asString(release.get("tag_name"), null));
            if (tagged == null || tagged.isPreRelease()) {
                continue;
            }
            if (best == null || tagged.compareTo(best) > 0) {
                best = tagged;
                bestUrl = Json.asString(release.get("html_url"), RELEASES_PAGE);
            }
        }

        if (best == null || best.compareTo(current) <= 0) {
            return Optional.empty();
        }
        return Optional.of(new Available(best.text(), bestUrl));
    }
}
