package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import java.util.Objects;

/** One successful rewrite, including the exact before/after nodes. */
public record TransformationStep(
        int pass,
        String ruleId,
        String expressionPath,
        MathExpression before,
        MathExpression after) {
    public TransformationStep {
        if (pass < 1) {
            throw new IllegalArgumentException("pass must be positive");
        }
        Objects.requireNonNull(ruleId, "ruleId");
        Objects.requireNonNull(expressionPath, "expressionPath");
        Objects.requireNonNull(before, "before");
        Objects.requireNonNull(after, "after");
        if (ruleId.isBlank()) {
            throw new IllegalArgumentException("ruleId must not be blank");
        }
        if (expressionPath.isBlank()) {
            throw new IllegalArgumentException("expressionPath must not be blank");
        }
        if (before.equals(after)) {
            throw new IllegalArgumentException("a transformation step must change the expression");
        }
    }
}
