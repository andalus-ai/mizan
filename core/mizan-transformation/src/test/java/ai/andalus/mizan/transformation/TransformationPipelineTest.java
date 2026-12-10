package ai.andalus.mizan.transformation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.provenance.ArtifactId;\nimport ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import ai.andalus.mizan.math.ir.provenance.OffsetUnit;
import ai.andalus.mizan.math.ir.provenance.SourceId;
import ai.andalus.mizan.math.ir.provenance.SourceReference;
import ai.andalus.mizan.math.ir.provenance.SourceSpan;
import java.util.List;
import org.junit.jupiter.api.Test;

class TransformationPipelineTest {
    private static final SymbolExpression X = new SymbolExpression(new SymbolId("x"));
    private static final SymbolExpression Y = new SymbolExpression(new SymbolId("y"));

    @Test
    void rewritesChildrenInPostOrderAndRecordsTrace() {
        var expression = add(X, zero());
        var result = new TransformationPipeline(List.of(new AddZeroRule())).apply(expression);

        assertEquals(TransformationStatus.COMPLETED, result.status());
        assertEquals(X, result.expression());
        assertEquals(1, result.trace().size());
        assertEquals("$", result.trace().getFirst().expressionPath());
        assertEquals("algebra.add-zero", result.trace().getFirst().ruleId());
    }

    @Test
    void rewritesNestedNodesBeforeTheirParentsAndReportsStablePath() {
        var expression = add(add(X, zero()), Y);

        var result = new TransformationPipeline(List.of(new AddZeroRule())).apply(expression);

        assertEquals(TransformationStatus.COMPLETED, result.status());
        assertEquals(add(X, Y), result.expression());
        assertEquals("$.left", result.trace().getFirst().expressionPath());
    }

    @Test
    void doesNotApplyRuleWhenPreconditionIsUnknown() {
        RewriteRule rule = new AddZeroRule() {
            @Override
            public PreconditionResult checkPreconditions(
                    MathExpression expression, RewriteContext context) {
                return PreconditionResult.unknown("The required domain fact is not known");
            }
        };

        var expression = add(X, zero());
        var result = new TransformationPipeline(List.of(rule)).apply(expression);

        assertSame(expression, result.expression());
        assertTrue(result.completed());
        assertEquals(1, result.diagnostics().size());
        assertEquals(TransformationDiagnosticCode.PRECONDITION_UNKNOWN,
                result.diagnostics().getFirst().code());
        assertTrue(result.trace().isEmpty());
    }

    @Test
    void detectsRepeatedExpressionStates() {
        RewriteRule swap = new RewriteRule() {
            @Override
            public String id() {
                return "test.swap";
            }

            @Override
            public boolean matches(MathExpression expression) {
                return expression instanceof BinaryExpression binary
                        && binary.operator() == BinaryOperator.ADD;
            }

            @Override
            public PreconditionResult checkPreconditions(
                    MathExpression expression, RewriteContext context) {
                return PreconditionResult.satisfied("Addition operands may be exchanged");
            }

            @Override
            public MathExpression rewrite(MathExpression expression, RewriteContext context) {
                var binary = (BinaryExpression) expression;
                return new BinaryExpression(binary.operator(), binary.right(), binary.left());
            }
        };

        var result = new TransformationPipeline(List.of(swap),
                new TransformationOptions(8, 20)).apply(add(X, Y));

        assertEquals(TransformationStatus.CYCLE_DETECTED, result.status());
        assertEquals(2, result.trace().size());
        assertEquals(TransformationDiagnosticCode.CYCLE_DETECTED,
                result.diagnostics().getLast().code());
    }

    @Test
    void enforcesStepLimit() {
        var expression = add(add(X, zero()), add(Y, zero()));
        var result = new TransformationPipeline(
                List.of(new AddZeroRule()), new TransformationOptions(8, 1)).apply(expression);

        assertEquals(TransformationStatus.MAX_STEPS_REACHED, result.status());
        assertEquals(1, result.trace().size());
        assertEquals(TransformationDiagnosticCode.MAX_STEPS_REACHED,
                result.diagnostics().getLast().code());
    }

    @Test
    void supportsCallerCancellation() {
        var result = new TransformationPipeline(List.of(new AddZeroRule()))
                .apply(add(X, zero()), RewriteContext.empty(), () -> true);

        assertEquals(TransformationStatus.CANCELLED, result.status());
        assertTrue(result.trace().isEmpty());
    }

    @Test
    void propagatesArtifactLineageToDerivedOutput() {
        var source = new SourceReference(
                new SourceId("problem-statement"),
                new SourceSpan(12, 18, OffsetUnit.UTF16_CODE_UNIT));
        var input = new ArtifactProvenance(
                new ArtifactId("input-expression"), List.of(source), List.of());
        var request = TransformationRequest.withProvenance(
                add(X, zero()), input, new ArtifactId("normalized-expression"));

        var result = new TransformationPipeline(List.of(new AddZeroRule())).apply(request);

        assertTrue(result.provenance().isPresent());
        var provenance = result.provenance().orElseThrow();
        assertEquals(new ArtifactId("normalized-expression"), provenance.artifactId());
        assertEquals(List.of(new ArtifactId("input-expression")), provenance.derivedFrom());
        assertEquals(List.of(source), provenance.sources());
    }

    private static BinaryExpression add(MathExpression left, MathExpression right) {
        return new BinaryExpression(BinaryOperator.ADD, left, right);
    }

    private static NumericLiteral zero() {
        return new NumericLiteral(IntegerValue.of(0));
    }

    private static class AddZeroRule implements RewriteRule {
        @Override
        public String id() {
            return "algebra.add-zero";
        }

        @Override
        public boolean matches(MathExpression expression) {
            return expression instanceof BinaryExpression binary
                    && binary.operator() == BinaryOperator.ADD
                    && binary.right() instanceof NumericLiteral literal
                    && literal.value().equals(IntegerValue.of(0));
        }

        @Override
        public PreconditionResult checkPreconditions(
                MathExpression expression, RewriteContext context) {
            return PreconditionResult.satisfied("The additive identity is exact");
        }

        @Override
        public MathExpression rewrite(MathExpression expression, RewriteContext context) {
            return ((BinaryExpression) expression).left();
        }
    }
}
