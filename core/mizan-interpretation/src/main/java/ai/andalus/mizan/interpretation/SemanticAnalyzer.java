package ai.andalus.mizan.interpretation;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.FunctionCallExpression;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.UnaryExpression;
import ai.andalus.mizan.math.ir.expression.UnaryOperator;
import ai.andalus.mizan.math.ir.numeric.ApproximateValue;
import ai.andalus.mizan.math.ir.numeric.DecimalValue;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.numeric.RationalValue;
import ai.andalus.mizan.math.ir.proposition.ComparisonOperator;
import ai.andalus.mizan.math.ir.proposition.ComparisonProposition;
import ai.andalus.mizan.math.ir.proposition.LogicalProposition;
import ai.andalus.mizan.math.ir.proposition.PredicateProposition;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import ai.andalus.mizan.math.ir.type.FunctionType;
import ai.andalus.mizan.math.ir.type.MathType;
import ai.andalus.mizan.math.ir.type.ScalarType;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Performs deterministic semantic and type checks over existing Math IR nodes.
 * This service does not parse source text, evaluate expressions, or prove propositions.
 */
public final class SemanticAnalyzer {
    private final SemanticEnvironment environment;

    public SemanticAnalyzer(SemanticEnvironment environment) {
        this.environment = Objects.requireNonNull(environment, "environment");
    }

    public SemanticAnalysisResult analyzeExpression(MathExpression expression) {
        Objects.requireNonNull(expression, "expression");
        var diagnostics = new ArrayList<SemanticDiagnostic>();
        MathType type = infer(expression, diagnostics);
        return new SemanticAnalysisResult(Optional.ofNullable(type), diagnostics);
    }

    public SemanticAnalysisResult analyzeProposition(Proposition proposition) {
        Objects.requireNonNull(proposition, "proposition");
        var diagnostics = new ArrayList<SemanticDiagnostic>();
        validateProposition(proposition, diagnostics);
        return new SemanticAnalysisResult(Optional.empty(), diagnostics);
    }

    private MathType infer(MathExpression expression, List<SemanticDiagnostic> diagnostics) {
        if (expression instanceof NumericLiteral literal) {
            var value = literal.value();
            if (value instanceof IntegerValue) {
                return ScalarType.INTEGER;
            }
            if (value instanceof RationalValue || value instanceof DecimalValue) {
                // Finite decimals are exact rationals, not binary approximations.
                return ScalarType.RATIONAL;
            }
            if (value instanceof ApproximateValue) {
                return ScalarType.REAL;
            }
            return unsupported(diagnostics,
                    "Unsupported numeric literal: " + value.getClass().getSimpleName());
        }

        if (expression instanceof SymbolExpression symbol) {
            var declaration = environment.mathematicalContext().resolve(symbol.symbolId());
            if (declaration.isEmpty()) {
                error(diagnostics, DiagnosticCode.UNDECLARED_SYMBOL,
                        "No declaration exists for symbol '" + symbol.symbolId().value() + "'");
                return null;
            }
            return declaration.orElseThrow().type();
        }

        if (expression instanceof UnaryExpression unary) {
            MathType operand = infer(unary.operand(), diagnostics);
            if (!(operand instanceof ScalarType scalar)) {
                if (operand != null) {
                    error(diagnostics, DiagnosticCode.OPERATOR_REQUIRES_SCALAR,
                            unary.operator() + " requires a scalar operand");
                }
                return null;
            }
            if (unary.operator() == UnaryOperator.SQUARE_ROOT) {
                if (scalar == ScalarType.REAL || scalar == ScalarType.RATIONAL
                        || scalar == ScalarType.INTEGER) {
                    if (unary.operand() instanceof NumericLiteral literal) {
                        if (DomainAssumptionChecker.signum(literal) < 0) {
                            error(diagnostics, DiagnosticCode.SQUARE_ROOT_OF_NEGATIVE_LITERAL,
                                    "Square root of a negative real literal is not real");
                            return ScalarType.COMPLEX;
                        }
                        return ScalarType.REAL;
                    }
                    if (unary.operand() instanceof SymbolExpression symbol
                            && DomainAssumptionChecker.establishesNonNegative(
                                    environment.assumptions(), symbol)) {
                        return ScalarType.REAL;
                    }
                    warning(diagnostics, DiagnosticCode.SQUARE_ROOT_REQUIRES_NON_NEGATIVE_ARGUMENT,
                            "A real square-root operand requires an explicit non-negativity "
                                    + "assumption to establish a real result");
                    return ScalarType.COMPLEX;
                }
            }
            return inferUnary(unary.operator(), scalar);
        }

        if (expression instanceof BinaryExpression binary) {
            MathType left = infer(binary.left(), diagnostics);
            MathType right = infer(binary.right(), diagnostics);
            if (left == null || right == null) {
                return null;
            }
            if (!(left instanceof ScalarType leftScalar)
                    || !(right instanceof ScalarType rightScalar)) {
                error(diagnostics, DiagnosticCode.OPERATOR_REQUIRES_SCALAR,
                        binary.operator() + " currently requires scalar operands");
                return null;
            }
            if (binary.operator() == BinaryOperator.DIVIDE) {
                if (binary.right() instanceof NumericLiteral literal
                        && DomainAssumptionChecker.isZero(literal)) {
                    error(diagnostics, DiagnosticCode.DIVISION_BY_ZERO,
                            "A literal zero cannot be used as a denominator");
                } else if (!isKnownNonZeroDenominator(binary.right())) {
                    warning(diagnostics, DiagnosticCode.DIVISION_REQUIRES_NON_ZERO_DENOMINATOR,
                            "The denominator is not established to be non-zero; "
                                    + "provide an explicit non-zero assumption");
                }
            }
            if (binary.operator() == BinaryOperator.POWER) {
                if (leftScalar == ScalarType.COMPLEX
                        || rightScalar == ScalarType.COMPLEX
                        || rightScalar != ScalarType.INTEGER) {
                    return ScalarType.COMPLEX;
                }
                return leftScalar == ScalarType.INTEGER
                        ? ScalarType.RATIONAL : leftScalar;
            }
            ScalarType joined = join(leftScalar, rightScalar);
            if (binary.operator() == BinaryOperator.DIVIDE
                    && joined == ScalarType.INTEGER) {
                return ScalarType.RATIONAL;
            }
            return joined;
        }

        if (expression instanceof FunctionCallExpression call) {
            var declaration = environment.mathematicalContext().resolve(call.function());
            if (declaration.isEmpty()) {
                error(diagnostics, DiagnosticCode.UNDECLARED_FUNCTION,
                        "No declaration exists for function '" + call.function().value() + "'");
                return null;
            }
            if (!(declaration.orElseThrow().type() instanceof FunctionType functionType)) {
                error(diagnostics, DiagnosticCode.SYMBOL_IS_NOT_FUNCTION,
                        "Symbol '" + call.function().value() + "' is not declared as a function");
                return null;
            }
            List<MathType> expected = functionType.inputTypes();
            if (expected.size() != call.arguments().size()) {
                error(diagnostics, DiagnosticCode.FUNCTION_ARITY_MISMATCH,
                        "Function '" + call.function().value() + "' expects "
                                + expected.size() + " argument(s), received "
                                + call.arguments().size());
            }
            int count = Math.min(expected.size(), call.arguments().size());
            for (int i = 0; i < count; i++) {
                MathType actual = infer(call.arguments().get(i), diagnostics);
                if (actual != null && !accepts(expected.get(i), actual)) {
                    error(diagnostics, DiagnosticCode.FUNCTION_ARGUMENT_TYPE_MISMATCH,
                            "Argument " + (i + 1) + " of function '" + call.function().value()
                                    + "' expects " + expected.get(i) + " but received " + actual);
                }
            }
            return functionType.outputType();
        }

        return unsupported(diagnostics,
                "Unsupported expression node: " + expression.getClass().getName());
    }

    private MathType inferUnary(UnaryOperator operator, ScalarType operand) {
        return switch (operator) {
            case NEGATE -> operand;
            case ABSOLUTE_VALUE -> operand == ScalarType.COMPLEX ? ScalarType.REAL : operand;
            // Without a non-negativity assumption, the principal square root
            // of a real value may be complex.
            case SQUARE_ROOT -> ScalarType.COMPLEX;
        };
    }

    private void validateProposition(Proposition proposition, List<SemanticDiagnostic> diagnostics) {
        if (proposition instanceof TruthProposition) {
            return;
        }
        if (proposition instanceof ComparisonProposition comparison) {
            MathType left = infer(comparison.left(), diagnostics);
            MathType right = infer(comparison.right(), diagnostics);
            if (left == null || right == null) {
                return;
            }
            if (!(left instanceof ScalarType leftScalar)
                    || !(right instanceof ScalarType rightScalar)) {
                error(diagnostics, DiagnosticCode.INCOMPATIBLE_OPERANDS,
                        "Comparison operands have incompatible types: " + left + " and " + right);
                return;
            }
            if (isOrdering(comparison.operator())
                    && (leftScalar == ScalarType.COMPLEX || rightScalar == ScalarType.COMPLEX)) {
                error(diagnostics, DiagnosticCode.ORDERING_REQUIRES_REAL_SCALAR,
                        "Ordering comparisons are not defined for complex values");
            }
            return;
        }
        if (proposition instanceof PredicateProposition predicate) {
            var declaration = environment.resolvePredicate(predicate.predicateId());
            if (declaration.isEmpty()) {
                error(diagnostics, DiagnosticCode.UNDECLARED_PREDICATE,
                        "No declaration exists for predicate '"
                                + predicate.predicateId().value() + "'");
                return;
            }
            List<MathType> expected = declaration.orElseThrow().argumentTypes();
            if (expected.size() != predicate.arguments().size()) {
                error(diagnostics, DiagnosticCode.FUNCTION_ARITY_MISMATCH,
                        "Predicate '" + predicate.predicateId().value() + "' expects "
                                + expected.size() + " argument(s), received "
                                + predicate.arguments().size());
            }
            int count = Math.min(expected.size(), predicate.arguments().size());
            for (int i = 0; i < count; i++) {
                MathType actual = infer(predicate.arguments().get(i), diagnostics);
                if (actual != null && !accepts(expected.get(i), actual)) {
                    error(diagnostics, DiagnosticCode.FUNCTION_ARGUMENT_TYPE_MISMATCH,
                            "Argument " + (i + 1) + " of predicate '"
                                    + predicate.predicateId().value() + "' expects "
                                    + expected.get(i) + " but received " + actual);
                }
            }
            return;
        }
        if (proposition instanceof LogicalProposition logical) {
            logical.operands().forEach(operand -> validateProposition(operand, diagnostics));
            return;
        }
        error(diagnostics, DiagnosticCode.INVALID_PROPOSITION,
                "Unsupported proposition node: " + proposition.getClass().getName());
    }

    private boolean isKnownNonZeroDenominator(MathExpression denominator) {
        if (denominator instanceof NumericLiteral literal) {
            return !DomainAssumptionChecker.isZero(literal);
        }
        return denominator instanceof SymbolExpression symbol
                && DomainAssumptionChecker.establishesNonZero(environment.assumptions(), symbol);
    }

    private static boolean isOrdering(ComparisonOperator operator) {
        return switch (operator) {
            case LESS_THAN, LESS_THAN_OR_EQUAL, GREATER_THAN, GREATER_THAN_OR_EQUAL -> true;
            case EQUAL, NOT_EQUAL -> false;
        };
    }

    private static boolean accepts(MathType expected, MathType actual) {
        if (expected.equals(actual)) {
            return true;
        }
        return expected instanceof ScalarType expectedScalar
                && actual instanceof ScalarType actualScalar
                && rank(expectedScalar) >= rank(actualScalar);
    }

    private static ScalarType join(ScalarType left, ScalarType right) {
        return rank(left) >= rank(right) ? left : right;
    }

    private static int rank(ScalarType type) {
        return switch (type) {
            case INTEGER -> 0;
            case RATIONAL -> 1;
            case REAL -> 2;
            case COMPLEX -> 3;
        };
    }

    private static MathType unsupported(List<SemanticDiagnostic> diagnostics, String message) {
        error(diagnostics, DiagnosticCode.UNSUPPORTED_EXPRESSION_TYPE, message);
        return null;
    }

    private static void error(
            List<SemanticDiagnostic> diagnostics, DiagnosticCode code, String message) {
        diagnostics.add(new SemanticDiagnostic(DiagnosticSeverity.ERROR, code, message));
    }

    private static void warning(
            List<SemanticDiagnostic> diagnostics, DiagnosticCode code, String message) {
        diagnostics.add(new SemanticDiagnostic(DiagnosticSeverity.WARNING, code, message));
    }
}
