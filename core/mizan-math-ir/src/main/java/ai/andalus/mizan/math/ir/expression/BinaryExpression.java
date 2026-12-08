package ai.andalus.mizan.math.ir.expression;

import java.util.Objects;

/** An application of a binary mathematical operator. */
public record BinaryExpression(
        BinaryOperator operator,
        MathExpression left,
        MathExpression right) implements MathExpression {

    public BinaryExpression {
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(right, "right");
    }
}
