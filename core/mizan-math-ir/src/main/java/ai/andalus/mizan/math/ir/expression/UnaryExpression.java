package ai.andalus.mizan.math.ir.expression;

import java.util.Objects;

/** An application of a unary mathematical operator. */
public record UnaryExpression(UnaryOperator operator, MathExpression operand)
        implements MathExpression {

    public UnaryExpression {
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(operand, "operand");
    }
}
