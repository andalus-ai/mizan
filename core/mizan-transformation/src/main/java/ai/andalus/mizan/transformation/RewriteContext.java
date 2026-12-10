package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import java.util.Objects;

/** Immutable facts explicitly available to a rewrite rule. */
public record RewriteContext(AssumptionSet assumptions) {
    public RewriteContext {
        Objects.requireNonNull(assumptions, "assumptions");
    }

    public static RewriteContext empty() {
        return new RewriteContext(AssumptionSet.empty());
    }
}
