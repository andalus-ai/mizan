package ai.andalus.mizan.transformation.arithmetic;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.numeric.ApproximateValue;
import ai.andalus.mizan.math.ir.numeric.DecimalValue;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.numeric.NumericValue;
import ai.andalus.mizan.math.ir.numeric.RationalValue;
import ai.andalus.mizan.transformation.PreconditionResult;
import ai.andalus.mizan.transformation.RewriteContext;
import ai.andalus.mizan.transformation.RewriteRule;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Optional;

/** Folds supported binary operations over exact numeric literals only. */
public final class ExactNumericConstantFoldingRule implements RewriteRule {
    public static final String RULE_ID = "numeric.exact-constant-folding";

    @Override
    public String id() { return RULE_ID; }

    @Override
    public boolean matches(MathExpression expression) {
        return expression instanceof BinaryExpression binary
                && binary.left() instanceof NumericLiteral
                && binary.right() instanceof NumericLiteral;
    }

    @Override
    public PreconditionResult checkPreconditions(MathExpression expression, RewriteContext context) {
        if (!matches(expression)) {
            return PreconditionResult.notSatisfied("Expression is not a binary operation over numeric literals");
        }
        return fold((BinaryExpression) expression).isPresent()
                ? PreconditionResult.satisfied("Operation has a supported exact numeric result")
                : PreconditionResult.notSatisfied("Operation has no supported exact result in the current numeric representation");
    }

    @Override
    public MathExpression rewrite(MathExpression expression, RewriteContext context) {
        if (!matches(expression)) {
            throw new IllegalArgumentException("expression must be a binary operation over numeric literals");
        }
        BinaryExpression binary = (BinaryExpression) expression;
        NumericValue result = fold(binary).orElseThrow(
                () -> new IllegalStateException("exact numeric fold precondition was not satisfied"));
        return new NumericLiteral(result);
    }

    private Optional<NumericValue> fold(BinaryExpression expression) {
        NumericValue left = ((NumericLiteral) expression.left()).value();
        NumericValue right = ((NumericLiteral) expression.right()).value();
        if (left instanceof ApproximateValue || right instanceof ApproximateValue) return Optional.empty();

        if (left instanceof DecimalValue || right instanceof DecimalValue) {
            if (!isDecimalFamily(left) || !isDecimalFamily(right)) return Optional.empty();
            return foldDecimals(expression.operator(), asDecimal(left), asDecimal(right));
        }
        if (isRationalFamily(left) && isRationalFamily(right)) {
            return foldRationals(expression.operator(), asRational(left), asRational(right),
                    left instanceof IntegerValue && right instanceof IntegerValue);
        }
        return Optional.empty();
    }

    private boolean isDecimalFamily(NumericValue value) {
        return value instanceof DecimalValue || value instanceof IntegerValue;
    }

    private boolean isRationalFamily(NumericValue value) {
        return value instanceof IntegerValue || value instanceof RationalValue;
    }

    private BigDecimal asDecimal(NumericValue value) {
        return value instanceof DecimalValue decimal
                ? decimal.value() : new BigDecimal(((IntegerValue) value).value());
    }

    private RationalValue asRational(NumericValue value) {
        return value instanceof RationalValue rational
                ? rational : new RationalValue(((IntegerValue) value).value(), BigInteger.ONE);
    }

    private Optional<NumericValue> foldDecimals(BinaryOperator operator, BigDecimal left, BigDecimal right) {
        try {
            return switch (operator) {
                case ADD -> Optional.of(new DecimalValue(left.add(right)));
                case SUBTRACT -> Optional.of(new DecimalValue(left.subtract(right)));
                case MULTIPLY -> Optional.of(new DecimalValue(left.multiply(right)));
                case DIVIDE -> right.signum() == 0 ? Optional.empty()
                        : Optional.of(new DecimalValue(left.divide(right)));
                case POWER -> Optional.empty();
            };
        } catch (ArithmeticException nonTerminatingOrUnsupportedExactResult) {
            return Optional.empty();
        }
    }

    private Optional<NumericValue> foldRationals(
            BinaryOperator operator, RationalValue left, RationalValue right, boolean bothIntegers) {
        BigInteger a = left.numerator(), b = left.denominator();
        BigInteger c = right.numerator(), d = right.denominator();
        return switch (operator) {
            case ADD -> Optional.of(fromFraction(a.multiply(d).add(c.multiply(b)), b.multiply(d), bothIntegers));
            case SUBTRACT -> Optional.of(fromFraction(a.multiply(d).subtract(c.multiply(b)), b.multiply(d), bothIntegers));
            case MULTIPLY -> Optional.of(fromFraction(a.multiply(c), b.multiply(d), bothIntegers));
            case DIVIDE -> c.signum() == 0 ? Optional.empty()
                    : Optional.of(fromFraction(a.multiply(d), b.multiply(c), false));
            case POWER -> Optional.empty();
        };
    }

    private NumericValue fromFraction(BigInteger numerator, BigInteger denominator, boolean preserveInteger) {
        RationalValue reduced = new RationalValue(numerator, denominator);
        return preserveInteger && reduced.denominator().equals(BigInteger.ONE)
                ? new IntegerValue(reduced.numerator()) : reduced;
    }
}
