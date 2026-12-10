package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;

/**
 * A deterministic, local rewrite rule. The pipeline invokes {@link #rewrite}
 * only when the rule matches and its preconditions are explicitly satisfied.
 */
public interface RewriteRule {
    /** Stable identifier used in diagnostics and transformation traces. */
    String id();

    boolean matches(MathExpression expression);

    /**
     * Evaluate the rule's mathematical preconditions. Return UNKNOWN rather
     * than assuming a missing fact.
     */
    PreconditionResult checkPreconditions(
            MathExpression expression, RewriteContext context);

    /** Return the replacement expression; must not mutate the input. */
    MathExpression rewrite(MathExpression expression, RewriteContext context);
}
