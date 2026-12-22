package ai.andalus.mizan.lean;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Complete Lean source produced for one verification request.
 *
 * <p>The named declaration must be the theorem whose proof is being checked.
 * The adapter appends a Lean command to inspect its axiom dependencies.</p>
 */
public record LeanSource(String theoremName, String source) {

    private static final Pattern THEOREM_NAME =
            Pattern.compile("[A-Za-z_][A-Za-z0-9_']*(\\.[A-Za-z_][A-Za-z0-9_']*)*");

    public LeanSource {
        Objects.requireNonNull(theoremName, "theoremName");
        if (!THEOREM_NAME.matcher(theoremName).matches()) {
            throw new IllegalArgumentException("theoremName must be a qualified Lean identifier");
        }
        Objects.requireNonNull(source, "source");
        if (source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }
    }
}
