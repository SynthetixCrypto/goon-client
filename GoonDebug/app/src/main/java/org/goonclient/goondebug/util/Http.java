package org.goonclient.goondebug.util;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;

public final class Http {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.NORMAL)
            .connectTimeout(Duration.ofSeconds(30))
            .build();

    private static final String USER_AGENT = "GoonDebug/1.0 (GoonClient)";
    private static final int MAX_ATTEMPTS = 3;

    public static String getString(String url) throws IOException {
        return withRetries(url, () -> {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofSeconds(60))
                    .GET()
                    .build();
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode() + " for " + url);
            }
            return response.body();
        });
    }

    public static String getStringOnce(String url, Duration timeout, String accept) throws IOException {
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                .header("User-Agent", USER_AGENT)
                .timeout(timeout)
                .GET();
        if (accept != null) {
            builder.header("Accept", accept);
        }
        try {
            HttpResponse<String> response = CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode() + " for " + url);
            }
            return response.body();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("interrupted while fetching " + url, e);
        }
    }

    public static byte[] getBytes(String url) throws IOException {
        return withRetries(url, () -> {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("User-Agent", USER_AGENT)
                    .timeout(Duration.ofMinutes(5))
                    .GET()
                    .build();
            HttpResponse<byte[]> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() != 200) {
                throw new IOException("HTTP " + response.statusCode() + " for " + url);
            }
            return response.body();
        });
    }

    public static void download(String url, Path target, String expectedSha1, String expectedSha512)
            throws IOException {
        if (Files.exists(target) && matches(target, expectedSha1, expectedSha512)) {
            Log.debug("already present: " + target.getFileName());
            return;
        }

        byte[] body = getBytes(url);
        if (expectedSha1 != null && !expectedSha1.isBlank()) {
            verify(body, "SHA-1", expectedSha1, url);
        } else if (expectedSha512 != null && !expectedSha512.isBlank()) {
            verify(body, "SHA-512", expectedSha512, url);
        }

        Path parent = target.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path tmp = target.resolveSibling(target.getFileName() + ".part");
        Files.write(tmp, body);
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static boolean matches(Path file, String sha1, String sha512) {
        try {
            byte[] existing = Files.readAllBytes(file);
            if (sha1 != null && !sha1.isBlank()) {
                return hash(existing, "SHA-1").equalsIgnoreCase(sha1);
            }
            if (sha512 != null && !sha512.isBlank()) {
                return hash(existing, "SHA-512").equalsIgnoreCase(sha512);
            }
            return false;
        } catch (IOException e) {
            return false;
        }
    }

    private static void verify(byte[] body, String algorithm, String expected, String url) throws IOException {
        String actual = hash(body, algorithm);
        if (!actual.equalsIgnoreCase(expected)) {
            throw new IOException(algorithm + " mismatch for " + url
                    + " (expected " + expected + ", got " + actual + ")");
        }
    }

    public static String hash(byte[] data, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            return HexFormat.of().formatHex(digest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(algorithm + " is unavailable", e);
        }
    }

    public static String sha1(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return hash(in.readAllBytes(), "SHA-1");
        }
    }

    private interface Attempt<T> {
        T run() throws IOException, InterruptedException;
    }

    private static <T> T withRetries(String url, Attempt<T> attempt) throws IOException {
        IOException last = null;
        for (int i = 1; i <= MAX_ATTEMPTS; i++) {
            try {
                return attempt.run();
            } catch (IOException e) {
                last = e;
                Log.debug("attempt " + i + "/" + MAX_ATTEMPTS + " failed for " + url + ": " + e.getMessage());
                sleep(500L * i);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IOException("interrupted while fetching " + url, e);
            }
        }
        throw new IOException("giving up on " + url + " after " + MAX_ATTEMPTS + " attempts", last);
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
