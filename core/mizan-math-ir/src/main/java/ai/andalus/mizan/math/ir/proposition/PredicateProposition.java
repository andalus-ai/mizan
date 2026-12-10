package ai.andalus.mizan.math.ir.proposition;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import java.util.List;
import java.util.Objects;

/** Application of a declared predicate symbol to mathematical expressions. */
public record PredicateProposition(
        SymbolId predicateId,
        List<MathExpression> arguments) implements Proposition {

    public PredicateProposition {
        Objects.requireNonNull(predicateId, "predicateId");
        arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
    }
}
