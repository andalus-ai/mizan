package ai.andalus.mizan.math.ir.proposition;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import java.util.Objects;

/** A relation comparing two mathematical expressions. */
public record ComparisonProposition(
        MathExpression left,
        ComparisonOperator operator,
        MathExpression right) implements Proposition {

    public ComparisonProposition {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(right, "right");
    }
}
