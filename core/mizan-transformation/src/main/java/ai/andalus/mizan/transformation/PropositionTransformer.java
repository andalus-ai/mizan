package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.proposition.ComparisonProposition;
import ai.andalus.mizan.math.ir.proposition.LogicalProposition;
import ai.andalus.mizan.math.ir.proposition.PredicateProposition;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable structural proposition transformer.
 *
 * <p>Logical children are transformed recursively. Expressions embedded in
 * comparisons and predicate arguments are delegated to {@link #transformExpression}
 * so callers can reuse the expression transformation API without duplicating
 * proposition traversal.</p>
 */
public interface PropositionTransformer extends PropositionVisitor<Proposition, Void> {
    default Proposition transform(Proposition proposition) {
        return visit(proposition, null);
    }

    /**
     * Transforms an expression embedded in a proposition. Override this hook
     * to apply an existing {@link MathExpressionTransformer}; the default is
     * an identity transformation.
     */
    default MathExpression transformExpression(MathExpression expression) {
        Objects.requireNonNull(expression, "expression");
        return expression;
    }

    @Override
    default Proposition visitComparisonProposition(
            ComparisonProposition proposition, Void ignored) {
        MathExpression left = Objects.requireNonNull(
                transformExpression(proposition.left()), "transformed left expression");
        MathExpression right = Objects.requireNonNull(
                transformExpression(proposition.right()), "transformed right expression");
        return left == proposition.left() && right == proposition.right()
                ? proposition
                : new ComparisonProposition(left, proposition.operator(), right);
    }

    @Override
    default Proposition visitPredicateProposition(
            PredicateProposition proposition, Void ignored) {
        List<MathExpression> transformed = new ArrayList<>(proposition.arguments().size());
        boolean changed = false;
        for (MathExpression argument : proposition.arguments()) {
            MathExpression next = Objects.requireNonNull(
                    transformExpression(argument), "transformed predicate argument");
            transformed.add(next);
            changed |= next != argument;
        }
        return changed
                ? new PredicateProposition(proposition.predicateId(), transformed)
                : proposition;
    }

    @Override
    default Proposition visitLogicalProposition(
            LogicalProposition proposition, Void ignored) {
        List<Proposition> transformed = new ArrayList<>(proposition.operands().size());
        boolean changed = false;
        for (Proposition operand : proposition.operands()) {
            Proposition next = Objects.requireNonNull(
                    transform(operand), "transformed proposition operand");
            transformed.add(next);
            changed |= next != operand;
        }
        return changed
                ? new LogicalProposition(proposition.operator(), transformed)
                : proposition;
    }

    @Override
    default Proposition visitTruthProposition(TruthProposition proposition, Void ignored) {
        return proposition;
    }
}
