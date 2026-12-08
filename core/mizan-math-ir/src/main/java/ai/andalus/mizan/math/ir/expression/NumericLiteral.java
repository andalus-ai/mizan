package ai.andalus.mizan.math.ir.expression;

import ai.andalus.mizan.math.ir.numeric.NumericValue;
import java.util.Objects;

/** A numeric value embedded in a mathematical expression. */
public record NumericLiteral(NumericValue value) implements MathExpression {

    public NumericLiteral {
        Objects.requireNonNull(value, "value");
    }
}
