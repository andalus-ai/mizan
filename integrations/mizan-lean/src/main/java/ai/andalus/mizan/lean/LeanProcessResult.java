package ai.andalus.mizan.lean;

import java.time.Duration;
import java.util.Objects;

/** Result of one Lean executable invocation. */
record LeanProcessResult(int exitCode, String output, boolean timedOut, Duration elapsed) {

    LeanProcessResult {
        Objects.requireNonNull(output, "output");
        Objects.requireNonNull(elapsed, "elapsed");
        if (elapsed.isNegative()) {
            throw new IllegalArgumentException("elapsed must not be negative");
        }
    }
}
