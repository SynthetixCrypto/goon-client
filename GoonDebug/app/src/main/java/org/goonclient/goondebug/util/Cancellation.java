package org.goonclient.goondebug.util;

import java.io.IOException;

public final class Cancellation {

    public static final class Cancelled extends IOException {
        public Cancelled() {
            super("stopped at your request");
        }
    }

    public static final Cancellation NONE = new Cancellation();

    private volatile boolean cancelled;

    public void cancel() {
        cancelled = true;
    }

    public void check() throws Cancelled {
        if (cancelled) {
            throw new Cancelled();
        }
    }
}
