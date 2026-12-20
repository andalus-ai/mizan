package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.proposition.ComparisonProposition;
import ai.andalus.mizan.math.ir.proposition.LogicalProposition;
import ai.andalus.mizan.math.ir.proposition.PredicateProposition;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import java.util.Objects;

/**
 * Read-only, context-aware traversal contract for Math IR propositions.
 *
 * @param <R> visitor result type
 * @param <C> caller-supplied traversal context type
 */
public interface PropositionVisitor<R, C> {
    default R visit(Proposition proposition, C context) {
        Objects.requireNonNull(proposition, "proposition");
        if (proposition instanceof ComparisonProposition comparison) {
            return visitComparisonProposition(comparison, context);
        }
        if (proposition instanceof PredicateProposition predicate) {
            return visitPredicateProposition(predicate, context);
        }
        if (proposition instanceof LogicalProposition logical) {
            return visitLogicalProposition(logical, context);
        }
        if (proposition instanceof TruthProposition truth) {
            return visitTruthProposition(truth, context);
        }
        throw new IllegalArgumentException(
                "Unsupported Math IR proposition: " + proposition.getClass().getName());
    }

    R visitComparisonProposition(ComparisonProposition proposition, C context);

    R visitPredicateProposition(PredicateProposition proposition, C context);

    R visitLogicalProposition(LogicalProposition proposition, C context);

    R visitTruthProposition(TruthProposition proposition, C context);
}
