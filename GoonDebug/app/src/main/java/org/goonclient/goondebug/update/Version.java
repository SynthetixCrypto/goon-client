package org.goonclient.goondebug.update;

import java.util.ArrayList;
import java.util.List;

public final class Version implements Comparable<Version> {

    private final List<Integer> numbers;
    private final String preRelease;
    private final String text;

    private Version(List<Integer> numbers, String preRelease, String text) {
        this.numbers = numbers;
        this.preRelease = preRelease;
        this.text = text;
    }

    public static Version parse(String tag) {
        if (tag == null) {
            return null;
        }
        String trimmed = tag.trim();
        if (trimmed.isEmpty()) {
            return null;
        }

        String body = trimmed;
        if (body.charAt(0) == 'v' || body.charAt(0) == 'V') {
            body = body.substring(1);
        }
        int build = body.indexOf('+');
        if (build >= 0) {
            body = body.substring(0, build);
        }
        String preRelease = null;
        int dash = body.indexOf('-');
        if (dash >= 0) {
            preRelease = body.substring(dash + 1);
            body = body.substring(0, dash);
        }

        List<Integer> numbers = new ArrayList<>(3);
        for (String part : body.split("\\.")) {
            if (part.isEmpty()) {
                continue;
            }
            int digits = 0;
            while (digits < part.length() && Character.isDigit(part.charAt(digits))) {
                digits++;
            }
            if (digits == 0) {
                break;
            }
            try {
                numbers.add(Integer.parseInt(part.substring(0, digits)));
            } catch (NumberFormatException e) {
                break;
            }
            if (digits < part.length()) {
                break;
            }
        }
        if (numbers.isEmpty()) {
            return null;
        }
        while (numbers.size() > 1 && numbers.get(numbers.size() - 1) == 0) {
            numbers.removeLast();
        }
        return new Version(List.copyOf(numbers), preRelease == null || preRelease.isEmpty() ? null : preRelease,
                trimmed);
    }

    public boolean isPreRelease() {
        return preRelease != null;
    }

    /** The tag exactly as it was written, for showing back to the user. */
    public String text() {
        return text;
    }

    @Override
    public int compareTo(Version other) {
        int size = Math.max(numbers.size(), other.numbers.size());
        for (int i = 0; i < size; i++) {
            int mine = i < numbers.size() ? numbers.get(i) : 0;
            int theirs = i < other.numbers.size() ? other.numbers.get(i) : 0;
            if (mine != theirs) {
                return Integer.compare(mine, theirs);
            }
        }
        if (preRelease == null && other.preRelease == null) {
            return 0;
        }
        if (preRelease == null) {
            return 1;
        }
        if (other.preRelease == null) {
            return -1;
        }
        return comparePreRelease(preRelease, other.preRelease);
    }

    private static int comparePreRelease(String left, String right) {
        String[] mine = left.split("\\.");
        String[] theirs = right.split("\\.");
        int size = Math.max(mine.length, theirs.length);
        for (int i = 0; i < size; i++) {
            if (i >= mine.length) {
                return -1;
            }
            if (i >= theirs.length) {
                return 1;
            }
            Integer a = number(mine[i]);
            Integer b = number(theirs[i]);
            int result;
            if (a != null && b != null) {
                result = Integer.compare(a, b);
            } else if (a != null) {
                result = -1;
            } else if (b != null) {
                result = 1;
            } else {
                result = mine[i].compareTo(theirs[i]);
            }
            if (result != 0) {
                return result;
            }
        }
        return 0;
    }

    private static Integer number(String part) {
        if (part.isEmpty()) {
            return null;
        }
        for (int i = 0; i < part.length(); i++) {
            if (!Character.isDigit(part.charAt(i))) {
                return null;
            }
        }
        try {
            return Integer.parseInt(part);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Version v && compareTo(v) == 0;
    }

    @Override
    public int hashCode() {
        return numbers.hashCode() * 31 + (preRelease == null ? 0 : preRelease.hashCode());
    }

    @Override
    public String toString() {
        return text;
    }
}
