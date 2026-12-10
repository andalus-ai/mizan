package ai.andalus.mizan.math.ir.proposition;

import java.util.List;
import java.util.Objects;

/**
 * A logical connective applied to propositions.
 *
 * <p>NOT is unary; all other operators are binary. Larger expressions are
 * represented as trees, keeping arity explicit and predictable.</p>
 */
public record LogicalProposition(
        LogicalOperator operator,
        List<Proposition> operands) implements Proposition {

    public LogicalProposition {
        Objects.requireNonNull(operator, "operator");
        operands = List.copyOf(Objects.requireNonNull(operands, "operands"));
        int expected = operator == LogicalOperator.NOT ? 1 : 2;
        if (operands.size() != expected) {
            throw new IllegalArgumentException(
                    operator + " requires exactly " + expected + " operand(s)");
        }
    }

    public static LogicalProposition not(Proposition proposition) {
        return new LogicalProposition(LogicalOperator.NOT, List.of(proposition));
    }

    public static LogicalProposition and(Proposition left, Proposition right) {
        return new LogicalProposition(LogicalOperator.AND, List.of(left, right));
    }

    public static LogicalProposition implies(Proposition premise, Proposition conclusion) {
        return new LogicalProposition(LogicalOperator.IMPLIES, List.of(premise, conclusion));
    }
}
