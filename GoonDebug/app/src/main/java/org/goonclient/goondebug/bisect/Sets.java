package org.goonclient.goondebug.bisect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class Sets {

    public static List<List<String>> split(List<String> items) {
        if (items.isEmpty()) {
            return List.of(List.of(), List.of());
        }
        int mid = (items.size() + 1) / 2;
        return List.of(
                List.copyOf(items.subList(0, mid)),
                List.copyOf(items.subList(mid, items.size())));
    }

    public static Set<String> union(Set<String> a, Set<String> b) {
        Set<String> out = new LinkedHashSet<>(a);
        out.addAll(b);
        return out;
    }

    public static Set<String> of(Collection<String> items) {
        return new LinkedHashSet<>(items);
    }

    public static List<String> sorted(Collection<String> items) {
        return new ArrayList<>(new TreeSet<>(items));
    }

    public static String format(Collection<String> items) {
        if (items.isEmpty()) {
            return "[]";
        }
        return "[" + String.join(", ", new TreeSet<>(items)) + "]";
    }
}
