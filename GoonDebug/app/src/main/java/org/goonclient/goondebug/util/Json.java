package org.goonclient.goondebug.util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Json {

    private final String src;
    private int pos;

    private Json(String src) {
        this.src = src;
    }

    public static Object parse(String text) {
        Json p = new Json(text);
        p.skipWhitespaceAndComments();
        Object value = p.readValue();
        p.skipWhitespaceAndComments();
        if (p.pos < p.src.length()) {
            throw new JsonException("trailing content at offset " + p.pos);
        }
        return value;
    }

    public static Map<String, Object> parseObject(String text) {
        Object value = parse(text);
        if (!(value instanceof Map)) {
            throw new JsonException("expected a JSON object at the root");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) value;
        return map;
    }


    @SuppressWarnings("unchecked")
    public static Map<String, Object> asObject(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : Collections.emptyMap();
    }

    @SuppressWarnings("unchecked")
    public static List<Object> asArray(Object value) {
        return value instanceof List ? (List<Object>) value : Collections.emptyList();
    }

    public static String asString(Object value, String fallback) {
        return value instanceof String s ? s : fallback;
    }

    public static long asLong(Object value, long fallback) {
        return value instanceof Double d ? d.longValue() : fallback;
    }

    public static boolean asBoolean(Object value, boolean fallback) {
        return value instanceof Boolean b ? b : fallback;
    }

    public static Object path(Object root, String dotted) {
        Object current = root;
        for (String part : dotted.split("\\.")) {
            if (!(current instanceof Map)) {
                return null;
            }
            current = ((Map<?, ?>) current).get(part);
        }
        return current;
    }


    private Object readValue() {
        if (pos >= src.length()) {
            throw new JsonException("unexpected end of input");
        }
        char c = src.charAt(pos);
        return switch (c) {
            case '{' -> readObjectValue();
            case '[' -> readArray();
            case '"', '\'' -> readString();
            case 't', 'f' -> readBoolean();
            case 'n' -> readNull();
            default -> readNumber();
        };
    }

    private Map<String, Object> readObjectValue() {
        expect('{');
        Map<String, Object> out = new LinkedHashMap<>();
        skipWhitespaceAndComments();
        if (peek() == '}') {
            pos++;
            return out;
        }
        while (true) {
            skipWhitespaceAndComments();
            String key = readString();
            skipWhitespaceAndComments();
            expect(':');
            skipWhitespaceAndComments();
            out.put(key, readValue());
            skipWhitespaceAndComments();
            char c = peek();
            if (c == ',') {
                pos++;
                skipWhitespaceAndComments();
                if (peek() == '}') {
                    pos++;
                    return out;
                }
            } else if (c == '}') {
                pos++;
                return out;
            } else {
                throw new JsonException("expected ',' or '}' at offset " + pos);
            }
        }
    }

    private List<Object> readArray() {
        expect('[');
        List<Object> out = new ArrayList<>();
        skipWhitespaceAndComments();
        if (peek() == ']') {
            pos++;
            return out;
        }
        while (true) {
            skipWhitespaceAndComments();
            out.add(readValue());
            skipWhitespaceAndComments();
            char c = peek();
            if (c == ',') {
                pos++;
                skipWhitespaceAndComments();
                if (peek() == ']') {
                    pos++;
                    return out;
                }
            } else if (c == ']') {
                pos++;
                return out;
            } else {
                throw new JsonException("expected ',' or ']' at offset " + pos);
            }
        }
    }

    private String readString() {
        char quote = peek();
        if (quote != '"' && quote != '\'') {
            return readBareKey();
        }
        pos++;
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (pos >= src.length()) {
                throw new JsonException("unterminated string");
            }
            char c = src.charAt(pos++);
            if (c == quote) {
                return sb.toString();
            }
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char esc = src.charAt(pos++);
            switch (esc) {
                case '"' -> sb.append('"');
                case '\'' -> sb.append('\'');
                case '\\' -> sb.append('\\');
                case '/' -> sb.append('/');
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'u' -> {
                    sb.append((char) Integer.parseInt(src.substring(pos, pos + 4), 16));
                    pos += 4;
                }
                default -> sb.append(esc);
            }
        }
    }

    private String readBareKey() {
        int start = pos;
        while (pos < src.length() && (Character.isLetterOrDigit(src.charAt(pos))
                || src.charAt(pos) == '_' || src.charAt(pos) == '-' || src.charAt(pos) == '$')) {
            pos++;
        }
        if (start == pos) {
            throw new JsonException("expected a key at offset " + pos);
        }
        return src.substring(start, pos);
    }

    private Boolean readBoolean() {
        if (src.startsWith("true", pos)) {
            pos += 4;
            return Boolean.TRUE;
        }
        if (src.startsWith("false", pos)) {
            pos += 5;
            return Boolean.FALSE;
        }
        throw new JsonException("invalid literal at offset " + pos);
    }

    private Object readNull() {
        if (src.startsWith("null", pos)) {
            pos += 4;
            return null;
        }
        throw new JsonException("invalid literal at offset " + pos);
    }

    private Double readNumber() {
        int start = pos;
        while (pos < src.length() && "+-0123456789.eExXaAbBcCdDfF".indexOf(src.charAt(pos)) >= 0) {
            pos++;
        }
        String raw = src.substring(start, pos);
        try {
            if (raw.startsWith("0x") || raw.startsWith("0X")) {
                return (double) Long.parseLong(raw.substring(2), 16);
            }
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new JsonException("invalid number '" + raw + "' at offset " + start);
        }
    }

    private void skipWhitespaceAndComments() {
        while (pos < src.length()) {
            char c = src.charAt(pos);
            if (Character.isWhitespace(c)) {
                pos++;
            } else if (c == '/' && pos + 1 < src.length() && src.charAt(pos + 1) == '/') {
                while (pos < src.length() && src.charAt(pos) != '\n') {
                    pos++;
                }
            } else if (c == '/' && pos + 1 < src.length() && src.charAt(pos + 1) == '*') {
                pos += 2;
                while (pos + 1 < src.length() && !(src.charAt(pos) == '*' && src.charAt(pos + 1) == '/')) {
                    pos++;
                }
                pos += 2;
            } else {
                return;
            }
        }
    }

    private char peek() {
        if (pos >= src.length()) {
            throw new JsonException("unexpected end of input");
        }
        return src.charAt(pos);
    }

    private void expect(char c) {
        if (peek() != c) {
            throw new JsonException("expected '" + c + "' at offset " + pos);
        }
        pos++;
    }

    public static final class JsonException extends RuntimeException {
        public JsonException(String message) {
            super(message);
        }
    }
}
