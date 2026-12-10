package ai.andalus.mizan.interpretation;

import ai.andalus.mizan.math.ir.assumption.Assumption;
import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.numeric.ApproximateValue;
import ai.andalus.mizan.math.ir.numeric.DecimalValue;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.numeric.RationalValue;
import ai.andalus.mizan.math.ir.proposition.ComparisonOperator;
import ai.andalus.mizan.math.ir.proposition.ComparisonProposition;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Recognizes only direct, explicit one-variable comparison assumptions.
 * This deliberately is not a general-purpose theorem prover.
 */
final class DomainAssumptionChecker {
    private DomainAssumptionChecker() {
    }

    static boolean establishesNonZero(AssumptionSet assumptions, SymbolExpression symbol) {
        return assumptions.assumptions().values().stream()
                .map(Assumption::proposition)
                .filter(ComparisonProposition.class::isInstance)
                .map(ComparisonProposition.class::cast)
                .anyMatch(comparison -> isSymbolAndZero(
                        comparison.left(), comparison.right(), symbol)
                        && comparison.operator() == ComparisonOperator.NOT_EQUAL
                        || isSymbolAndZero(comparison.right(), comparison.left(), symbol)
                        && comparison.operator() == ComparisonOperator.NOT_EQUAL);
    }

    static boolean establishesNonNegative(AssumptionSet assumptions, SymbolExpression symbol) {
        return assumptions.assumptions().values().stream()
                .map(Assumption::proposition)
                .filter(ComparisonProposition.class::isInstance)
                .map(ComparisonProposition.class::cast)
                .anyMatch(comparison -> isSymbolAndZero(
                        comparison.left(), comparison.right(), symbol)
                        && (comparison.operator() == ComparisonOperator.GREATER_THAN
                        || comparison.operator() == ComparisonOperator.GREATER_THAN_OR_EQUAL)
                        || isSymbolAndZero(comparison.right(), comparison.left(), symbol)
                        && (comparison.operator() == ComparisonOperator.LESS_THAN
                        || comparison.operator() == ComparisonOperator.LESS_THAN_OR_EQUAL));
    }

    static boolean isZero(NumericLiteral literal) {
        return signum(literal) == 0;
    }

    static int signum(NumericLiteral literal) {
        var value = literal.value();
        if (value instanceof IntegerValue integer) {
            return integer.value().signum();
        }
        if (value instanceof RationalValue rational) {
            return rational.numerator().signum();
        }
        if (value instanceof DecimalValue decimal) {
            return decimal.value().signum();
        }
        if (value instanceof ApproximateValue approximate) {
            return Double.compare(approximate.value(), 0.0d);
        }
        throw new IllegalArgumentException("Unsupported numeric value: " + value.getClass());
    }

    private static boolean isSymbolAndZero(
            Object possibleSymbol, Object possibleZero, SymbolExpression expected) {
        return possibleSymbol instanceof SymbolExpression actual
                && actual.symbolId().equals(expected.symbolId())
                && possibleZero instanceof NumericLiteral literal
                && isZero(literal);
    }
}
