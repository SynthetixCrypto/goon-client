package org.goonclient.goondebug.util;

import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class Log {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final PrintStream OUT = System.out;

    private static final List<Consumer<String>> SINKS = new CopyOnWriteArrayList<>();

    private static Writer file;
    private static Path filePath;

    public static void addSink(Consumer<String> sink) {
        SINKS.add(sink);
    }

    public static void removeSink(Consumer<String> sink) {
        SINKS.remove(sink);
    }

    public static synchronized void toFile(Path path) {
        Path target = path.toAbsolutePath();
        if (file != null && target.equals(filePath)) {
            return;
        }
        close();
        try {
            Path parent = path.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            file = Files.newBufferedWriter(target, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            filePath = target;
            info("logging everything to " + target);
        } catch (IOException e) {
            warn("could not open the log file " + path + ": " + e.getMessage());
        }
    }

    public static void info(String message) {
        emit("INFO ", message);
    }

    public static void warn(String message) {
        emit("WARN ", message);
    }

    public static void error(String message) {
        emit("ERROR", message);
    }

    public static void debug(String message) {
        emit("DEBUG", message);
    }

    public static void game(String runId, String line) {
        emit("GAME ", "[" + runId + "] " + line);
    }

    public static void exception(String message, Throwable failure) {
        error(message);
        StringWriter buffer = new StringWriter();
        failure.printStackTrace(new PrintWriter(buffer));
        for (String line : buffer.toString().split("\\R")) {
            raw("    " + line);
        }
    }

    public static void section(String title) {
        blank();
        String bar = "=".repeat(Math.max(8, Math.min(72, title.length() + 4)));
        raw(bar);
        raw("  " + title);
        raw(bar);
    }

    public static void blank() {
        raw("");
    }

    public static synchronized void raw(String line) {
        publish(line);
    }

    private static synchronized void emit(String level, String message) {
        publish("[" + LocalTime.now().format(TIME) + "] " + level + "  " + message);
    }

    private static void publish(String line) {
        OUT.println(line);
        writeFile(line);
        for (Consumer<String> sink : SINKS) {
            try {
                sink.accept(line);
            } catch (RuntimeException e) {
                SINKS.remove(sink);
            }
        }
    }

    private static void writeFile(String line) {
        if (file == null) {
            return;
        }
        try {
            file.write(line);
            file.write(System.lineSeparator());
            file.flush();
        } catch (IOException e) {
            file = null;
            filePath = null;
        }
    }

    public static synchronized void close() {
        if (file != null) {
            try {
                file.close();
            } catch (IOException ignored) {
            }
            file = null;
            filePath = null;
        }
    }
}
