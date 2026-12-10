package ai.andalus.mizan.interpretation;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.assumption.Assumption;
import ai.andalus.mizan.math.ir.assumption.AssumptionId;
import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.context.MathematicalContext;
import ai.andalus.mizan.math.ir.context.SymbolDeclaration;
import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.FunctionCallExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.expression.UnaryExpression;
import ai.andalus.mizan.math.ir.expression.UnaryOperator;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.proposition.ComparisonOperator;
import ai.andalus.mizan.math.ir.proposition.ComparisonProposition;
import ai.andalus.mizan.math.ir.proposition.PredicateProposition;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import ai.andalus.mizan.math.ir.type.FunctionType;
import ai.andalus.mizan.math.ir.type.ScalarType;
import java.util.List;
import org.junit.jupiter.api.Test;

class SemanticAnalyzerTest {
    private static NumericLiteral integer(long value) {
        return new NumericLiteral(IntegerValue.of(value));
    }

    @Test
    void infersTypesForExactArithmetic() {
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(
                MathematicalContext.empty(), List.of()));
        var expression = new BinaryExpression(
                BinaryOperator.DIVIDE, integer(1), integer(2));

        var result = analyzer.analyzeExpression(expression);

        assertTrue(result.isValid());
        assertEquals(ScalarType.RATIONAL, result.inferredType().orElseThrow());
    }

    @Test
    void resolvesSymbolsThroughMathematicalContext() {
        var x = new SymbolId("x");
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(x, "x", ScalarType.REAL)));
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(context, List.of()));

        var result = analyzer.analyzeExpression(new SymbolExpression(x));

        assertTrue(result.isValid());
        assertEquals(ScalarType.REAL, result.inferredType().orElseThrow());
    }

    @Test
    void reportsUndeclaredSymbols() {
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(
                MathematicalContext.empty(), List.of()));

        var result = analyzer.analyzeExpression(
                new SymbolExpression(new SymbolId("missing")));

        assertFalse(result.isValid());
        assertEquals(DiagnosticCode.UNDECLARED_SYMBOL, result.diagnostics().getFirst().code());
    }

    @Test
    void validatesFunctionArityAndArgumentTypes() {
        var f = new SymbolId("f");
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(f, "f",
                        new FunctionType(List.of(ScalarType.REAL), ScalarType.REAL))));
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(context, List.of()));

        var valid = analyzer.analyzeExpression(new FunctionCallExpression(f, List.of(integer(4))));
        var invalid = analyzer.analyzeExpression(new FunctionCallExpression(f, List.of()));

        assertTrue(valid.isValid());
        assertFalse(invalid.isValid());
        assertEquals(DiagnosticCode.FUNCTION_ARITY_MISMATCH, invalid.diagnostics().getFirst().code());
    }

    @Test
    void validatesPredicateDeclarationsAndArgumentTypes() {
        var positive = new SymbolId("positive");
        var environment = SemanticEnvironment.of(
                MathematicalContext.empty(),
                List.of(new PredicateDeclaration(positive, "positive", List.of(ScalarType.REAL))));
        var analyzer = new SemanticAnalyzer(environment);

        var valid = analyzer.analyzeProposition(
                new PredicateProposition(positive, List.of(integer(3))));
        var invalid = analyzer.analyzeProposition(
                new PredicateProposition(positive, List.of()));

        assertTrue(valid.isValid());
        assertFalse(invalid.isValid());
        assertEquals(DiagnosticCode.FUNCTION_ARITY_MISMATCH, invalid.diagnostics().getFirst().code());
    }

    @Test
    void rejectsOrderingComparisonForComplexValues() {
        var z = new SymbolId("z");
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(z, "z", ScalarType.COMPLEX)));
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(context, List.of()));

        var result = analyzer.analyzeProposition(new ComparisonProposition(
                new SymbolExpression(z), ComparisonOperator.LESS_THAN, integer(2)));

        assertFalse(result.isValid());
        assertEquals(DiagnosticCode.ORDERING_REQUIRES_REAL_SCALAR,
                result.diagnostics().getFirst().code());
    }

    @Test
    void infersSquareRootOfNonNegativeLiteralAsReal() {
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(
                MathematicalContext.empty(), List.of()));
        var expression = new UnaryExpression(UnaryOperator.SQUARE_ROOT, integer(4));

        var result = analyzer.analyzeExpression(expression);

        assertTrue(result.isValid());
        assertEquals(ScalarType.REAL, result.inferredType().orElseThrow());
    }

    @Test
    void permitsEqualityAcrossRealAndComplexScalarTypes() {
        var z = new SymbolId("z");
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(z, "z", ScalarType.COMPLEX)));
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(context, List.of()));

        var result = analyzer.analyzeProposition(new ComparisonProposition(
                new SymbolExpression(z), ComparisonOperator.EQUAL, integer(2)));

        assertTrue(result.isValid());
    }

    @Test
    void acceptsTruthConstantsWithoutDiagnostics() {
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(
                MathematicalContext.empty(), List.of()));

        assertTrue(analyzer.analyzeProposition(TruthProposition.TRUE).isValid());
    }

    @Test
    void reportsNegativeSquareRootLiteralAsDomainError() {
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(
                MathematicalContext.empty(), List.of()));

        var result = analyzer.analyzeExpression(
                new UnaryExpression(UnaryOperator.SQUARE_ROOT, integer(-1)));

        assertFalse(result.isValid());
        assertEquals(DiagnosticCode.SQUARE_ROOT_OF_NEGATIVE_LITERAL,
                result.diagnostics().getFirst().code());
    }

    @Test
    void reportsUnknownSquareRootDomainAsWarning() {
        var x = new SymbolId("x");
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(x, "x", ScalarType.REAL)));
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(context, List.of()));

        var result = analyzer.analyzeExpression(new UnaryExpression(
                UnaryOperator.SQUARE_ROOT, new SymbolExpression(x)));

        assertTrue(result.isValid());
        assertEquals(ScalarType.COMPLEX, result.inferredType().orElseThrow());
        assertEquals(DiagnosticSeverity.WARNING, result.diagnostics().getFirst().severity());
        assertEquals(DiagnosticCode.SQUARE_ROOT_REQUIRES_NON_NEGATIVE_ARGUMENT,
                result.diagnostics().getFirst().code());
    }

    @Test
    void refinesSquareRootUsingExplicitNonNegativeAssumption() {
        var x = new SymbolId("x");
        var symbol = new SymbolExpression(x);
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(x, "x", ScalarType.REAL)));
        var assumptions = AssumptionSet.of(List.of(new Assumption(
                new AssumptionId("x-nonnegative"),
                new ComparisonProposition(
                        symbol, ComparisonOperator.GREATER_THAN_OR_EQUAL, integer(0)))));
        var analyzer = new SemanticAnalyzer(
                SemanticEnvironment.of(context, List.of(), assumptions));

        var result = analyzer.analyzeExpression(
                new UnaryExpression(UnaryOperator.SQUARE_ROOT, symbol));

        assertTrue(result.isValid());
        assertEquals(ScalarType.REAL, result.inferredType().orElseThrow());
        assertTrue(result.diagnostics().isEmpty());
    }

    @Test
    void rejectsLiteralDivisionByZero() {
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(
                MathematicalContext.empty(), List.of()));

        var result = analyzer.analyzeExpression(new BinaryExpression(
                BinaryOperator.DIVIDE, integer(1), integer(0)));

        assertFalse(result.isValid());
        assertEquals(DiagnosticCode.DIVISION_BY_ZERO,
                result.diagnostics().getFirst().code());
    }

    @Test
    void warnsWhenSymbolicDenominatorIsNotKnownToBeNonZero() {
        var x = new SymbolId("x");
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(x, "x", ScalarType.REAL)));
        var analyzer = new SemanticAnalyzer(SemanticEnvironment.of(context, List.of()));

        var result = analyzer.analyzeExpression(new BinaryExpression(
                BinaryOperator.DIVIDE, integer(1), new SymbolExpression(x)));

        assertTrue(result.isValid());
        assertEquals(DiagnosticSeverity.WARNING, result.diagnostics().getFirst().severity());
        assertEquals(DiagnosticCode.DIVISION_REQUIRES_NON_ZERO_DENOMINATOR,
                result.diagnostics().getFirst().code());
    }

    @Test
    void acceptsSymbolicDenominatorWithExplicitNonZeroAssumption() {
        var x = new SymbolId("x");
        var symbol = new SymbolExpression(x);
        var context = MathematicalContext.of(List.of(
                new SymbolDeclaration(x, "x", ScalarType.REAL)));
        var assumptions = AssumptionSet.of(List.of(new Assumption(
                new AssumptionId("x-nonzero"),
                new ComparisonProposition(symbol, ComparisonOperator.NOT_EQUAL, integer(0)))));
        var analyzer = new SemanticAnalyzer(
                SemanticEnvironment.of(context, List.of(), assumptions));

        var result = analyzer.analyzeExpression(new BinaryExpression(
                BinaryOperator.DIVIDE, integer(1), symbol));

        assertTrue(result.isValid());
        assertTrue(result.diagnostics().isEmpty());
    }
}
