package ai.andalus.mizan.transformation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.proposition.ComparisonOperator;
import ai.andalus.mizan.math.ir.proposition.ComparisonProposition;
import ai.andalus.mizan.math.ir.proposition.LogicalOperator;
import ai.andalus.mizan.math.ir.proposition.LogicalProposition;
import ai.andalus.mizan.math.ir.proposition.PredicateProposition;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import java.util.List;
import org.junit.jupiter.api.Test;

class PropositionTransformerTest {
    @Test
    void visitorDispatchesByPropositionTypeAndPassesContext() {
        PropositionVisitor<String, String> visitor = new PropositionVisitor<>() {
            @Override
            public String visitComparisonProposition(ComparisonProposition node, String context) {
                return context + ":comparison";
            }

            @Override
            public String visitPredicateProposition(PredicateProposition node, String context) {
                return context + ":predicate";
            }

            @Override
            public String visitLogicalProposition(LogicalProposition node, String context) {
                return context + ":logical";
            }

            @Override
            public String visitTruthProposition(TruthProposition node, String context) {
                return context + ":" + node.name().toLowerCase();
            }
        };

        assertEquals("inspect:comparison", visitor.visit(comparison(), "inspect"));
        assertEquals("inspect:predicate", visitor.visit(predicate(), "inspect"));
        assertEquals("inspect:logical", visitor.visit(
                LogicalProposition.not(TruthProposition.TRUE), "inspect"));
        assertEquals("inspect:true", visitor.visit(TruthProposition.TRUE, "inspect"));
    }

    @Test
    void preservesIdentityWhenNoPropositionOrExpressionChanges() {
        Proposition proposition = LogicalProposition.and(
                comparison(), predicate());
        assertSame(proposition, new PropositionTransformer() { }.transform(proposition));
    }

    @Test
    void transformsNestedLogicalPropositionsAndReusesExpressionTransformer() {
        SymbolExpression x = new SymbolExpression(new SymbolId("x"));
        Proposition input = LogicalProposition.and(
                new ComparisonProposition(x, ComparisonOperator.GREATER_THAN,
                        new NumericLiteral(IntegerValue.of(0))),
                new PredicateProposition(new SymbolId("positive"), List.of(x)));

        MathExpressionTransformer expressionTransformer = new MathExpressionTransformer() {
            @Override
            public MathExpression visitSymbolExpression(SymbolExpression symbol, Void ignored) {
                return symbol.symbolId().equals(new SymbolId("x"))
                        ? new SymbolExpression(new SymbolId("y")) : symbol;
            }
        };
        PropositionTransformer transformer = new PropositionTransformer() {
            @Override
            public MathExpression transformExpression(MathExpression expression) {
                return expressionTransformer.transform(expression);
            }
        };

        Proposition transformed = transformer.transform(input);
        assertNotSame(input, transformed);
        LogicalProposition logical = (LogicalProposition) transformed;
        ComparisonProposition comparison = (ComparisonProposition) logical.operands().getFirst();
        PredicateProposition predicate = (PredicateProposition) logical.operands().getLast();
        assertEquals(new SymbolId("y"), ((SymbolExpression) comparison.left()).symbolId());
        assertEquals(new SymbolId("y"),
                ((SymbolExpression) predicate.arguments().getFirst()).symbolId());
        assertSame(input, new PropositionTransformer() { }.transform(input));
    }

    @Test
    void rebuildsOnlyChangedPropositionPaths() {
        ComparisonProposition unchanged = comparison();
        Proposition input = LogicalProposition.and(unchanged, TruthProposition.TRUE);
        Proposition output = new PropositionTransformer() {
            @Override
            public Proposition visitTruthProposition(TruthProposition proposition, Void ignored) {
                return proposition == TruthProposition.TRUE ? TruthProposition.FALSE : proposition;
            }
        }.transform(input);

        LogicalProposition transformed = (LogicalProposition) output;
        assertNotSame(input, output);
        assertSame(unchanged, transformed.operands().getFirst());
        assertSame(TruthProposition.FALSE, transformed.operands().getLast());
    }

    private static ComparisonProposition comparison() {
        return new ComparisonProposition(
                new NumericLiteral(IntegerValue.of(1)),
                ComparisonOperator.LESS_THAN,
                new NumericLiteral(IntegerValue.of(2)));
    }

    private static PredicateProposition predicate() {
        return new PredicateProposition(new SymbolId("positive"),
                List.of(new SymbolExpression(new SymbolId("x"))));
    }
}
