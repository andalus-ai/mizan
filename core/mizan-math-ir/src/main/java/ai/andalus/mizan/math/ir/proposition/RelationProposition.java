package ai.andalus.mizan.math.ir.proposition;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import java.util.Objects;

/** A binary mathematical relation between two expressions. */
public record RelationProposition(
        MathExpression left,
        RelationOperator operator,
        MathExpression right) implements Proposition {

    public RelationProposition {
        Objects.requireNonNull(left, "left");
        Objects.requireNonNull(operator, "operator");
        Objects.requireNonNull(right, "right");
    }
}
