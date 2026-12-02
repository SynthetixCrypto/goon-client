package org.goonclient.goondebug.bisect;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class BinarySearch {

    public enum Kind {
        HALF,
        OTHER_HALF,
        VERIFICATION
    }

    public record Plan(Kind kind, Set<String> modIds) {
    }

    public enum Outcome {
        RUNNING,
        FOUND,
        NOTHING_FOUND,
        UNMEASURABLE
    }

    private List<String> candidates;

    private final Set<String> cleared = new TreeSet<>();

    private List<String> half = List.of();
    private List<String> otherHalf = List.of();

    private Plan pending;
    private boolean tryOtherHalf;
    private String suspect;
    private boolean suspectAloneReproduces;
    private boolean sawDegraded;

    private Outcome outcome = Outcome.RUNNING;
    private String explanation = "";
    private int testsRun;
    private int unmeasuredTests;
    private final int estimatedTests;

    public BinarySearch(Collection<String> candidates) {
        this.candidates = Sets.sorted(candidates);
        int size = Math.max(2, this.candidates.size());
        this.estimatedTests = (int) Math.ceil(Math.log(size) / Math.log(2)) + 1;
    }

    public Plan next() {
        if (outcome != Outcome.RUNNING) {
            return null;
        }
        if (tryOtherHalf) {
            pending = new Plan(Kind.OTHER_HALF, Sets.union(cleared, Sets.of(otherHalf)));
            return pending;
        }
        if (suspect != null) {
            pending = new Plan(Kind.VERIFICATION, Set.of(suspect));
            return pending;
        }
        if (candidates.size() <= 1) {
            narrowTo(candidates);
            return next();
        }

        List<List<String>> halves = Sets.split(candidates);
        half = halves.get(0);
        otherHalf = halves.get(1);
        pending = new Plan(Kind.HALF, Sets.union(cleared, Sets.of(half)));
        return pending;
    }

    public void record(TestOutcome result) {
        if (pending == null) {
            throw new IllegalStateException("no test is in progress");
        }
        testsRun++;
        Kind kind = pending.kind();
        pending = null;

        if (result == TestOutcome.INDETERMINATE) {
            unmeasuredTests++;
        }
        if (result == TestOutcome.FAIL) {
            sawDegraded = true;
        }

        switch (kind) {
            case HALF -> {
                tryOtherHalf = false;
                switch (result) {
                    case FAIL -> narrowTo(half);
                    case GOOD -> {
                        cleared.addAll(half);
                        narrowTo(otherHalf);
                    }
                    case INDETERMINATE -> tryOtherHalf = true;
                    default -> throw new IllegalStateException("unhandled outcome " + result);
                }
            }
            case OTHER_HALF -> {
                tryOtherHalf = false;
                switch (result) {
                    case FAIL -> narrowTo(otherHalf);
                    case GOOD -> {
                        cleared.addAll(otherHalf);
                        narrowTo(half);
                    }
                    case INDETERMINATE -> finish(Outcome.UNMEASURABLE,
                            "neither half of the remaining " + candidates.size()
                                    + " mods could be measured");
                    default -> throw new IllegalStateException("unhandled outcome " + result);
                }
            }
            case VERIFICATION -> {
                suspectAloneReproduces = result == TestOutcome.FAIL;
                if (suspectAloneReproduces) {
                    finish(Outcome.FOUND, suspect + " reproduces the loss on its own");
                } else if (sawDegraded) {
                    finish(Outcome.FOUND, suspect + " only costs frames alongside the rest of the pack");
                } else {
                    suspect = null;
                    finish(Outcome.NOTHING_FOUND,
                            "no test measured a degraded frame rate, so nothing was narrowed down");
                }
            }
            default -> throw new IllegalStateException("unhandled test kind " + kind);
        }
    }

    private void narrowTo(List<String> remaining) {
        candidates = remaining;
        if (remaining.isEmpty()) {
            finish(Outcome.NOTHING_FOUND,
                    "every candidate was cleared without reproducing the loss");
        } else if (remaining.size() == 1) {
            suspect = remaining.get(0);
        }
    }

    private void finish(Outcome result, String why) {
        this.outcome = result;
        this.explanation = why;
    }

    public boolean isFinished() {
        return outcome != Outcome.RUNNING;
    }

    public Outcome outcome() {
        return outcome;
    }

    public String culprit() {
        return outcome == Outcome.FOUND ? suspect : null;
    }

    public boolean culpritAloneReproduces() {
        return suspectAloneReproduces;
    }

    public String explanation() {
        return explanation;
    }

    public int testsRun() {
        return testsRun;
    }

    public int estimatedTests() {
        return estimatedTests + unmeasuredTests;
    }

    public List<String> candidates() {
        return new ArrayList<>(candidates);
    }
}
