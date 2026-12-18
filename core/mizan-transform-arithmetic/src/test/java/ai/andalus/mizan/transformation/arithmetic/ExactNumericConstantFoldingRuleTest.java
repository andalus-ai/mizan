package ai.andalus.mizan.transformation.arithmetic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.numeric.ApproximateValue;
import ai.andalus.mizan.math.ir.numeric.DecimalValue;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.numeric.RationalValue;
import ai.andalus.mizan.transformation.PreconditionResult;
import ai.andalus.mizan.transformation.RewriteContext;
import ai.andalus.mizan.transformation.TransformationPipeline;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExactNumericConstantFoldingRuleTest {
    private final ExactNumericConstantFoldingRule rule = new ExactNumericConstantFoldingRule();

    @Test
    void foldsIntegerArithmeticExactly() {
        MathExpression expression = binary(BinaryOperator.MULTIPLY, integer(12), integer(-3));
        assertEquals(new NumericLiteral(IntegerValue.of(-36)),
                new TransformationPipeline(List.of(rule)).apply(expression).expression());
    }

    @Test
    void foldsIntegerDivisionToReducedRational() {
        assertEquals(new NumericLiteral(RationalValue.of(3, 4)),
                rule.rewrite(binary(BinaryOperator.DIVIDE, integer(6), integer(8)), RewriteContext.empty()));
    }

    @Test
    void foldsRationalAddition() {
        MathExpression expression = binary(BinaryOperator.ADD,
                new NumericLiteral(RationalValue.of(1, 3)),
                new NumericLiteral(RationalValue.of(1, 6)));
        assertEquals(new NumericLiteral(RationalValue.of(1, 2)), rule.rewrite(expression, RewriteContext.empty()));
    }

    @Test
    void foldsExactDecimalMultiplication() {
        MathExpression expression = binary(BinaryOperator.MULTIPLY,
                new NumericLiteral(DecimalValue.of("1.20")),
                new NumericLiteral(DecimalValue.of("2.5")));
        assertEquals(new NumericLiteral(new DecimalValue(new BigDecimal("3.000"))),
                rule.rewrite(expression, RewriteContext.empty()));
    }

    @Test
    void foldsTerminatingDecimalDivisionButNotRepeatingDivision() {
        MathExpression terminating = binary(BinaryOperator.DIVIDE,
                new NumericLiteral(DecimalValue.of("1.00")), new NumericLiteral(DecimalValue.of("4")));
        MathExpression repeating = binary(BinaryOperator.DIVIDE,
                new NumericLiteral(DecimalValue.of("1")), new NumericLiteral(DecimalValue.of("3")));
        assertEquals(new NumericLiteral(DecimalValue.of("0.25")),
                rule.rewrite(terminating, RewriteContext.empty()));
        assertEquals(PreconditionResult.Status.NOT_SATISFIED,
                rule.checkPreconditions(repeating, RewriteContext.empty()));
    }

    @Test
    void excludesApproximateValuesAndDivisionByZero() {
        MathExpression approximate = binary(BinaryOperator.ADD,
                new NumericLiteral(new ApproximateValue(0.1)), new NumericLiteral(new ApproximateValue(0.2)));
        MathExpression divideByZero = binary(BinaryOperator.DIVIDE, integer(1), integer(0));
        assertEquals(PreconditionResult.Status.NOT_SATISFIED,
                rule.checkPreconditions(approximate, RewriteContext.empty()));
        assertEquals(PreconditionResult.Status.NOT_SATISFIED,
                rule.checkPreconditions(divideByZero, RewriteContext.empty()));
        assertFalse(rule.matches(integer(4)));
    }

    @Test
    void excludesMixedRationalDecimalAndPower() {
        MathExpression mixed = binary(BinaryOperator.ADD,
                new NumericLiteral(RationalValue.of(1, 2)), new NumericLiteral(DecimalValue.of("0.5")));
        MathExpression power = binary(BinaryOperator.POWER, integer(2), integer(8));
        assertEquals(PreconditionResult.Status.NOT_SATISFIED, rule.checkPreconditions(mixed, RewriteContext.empty()));
        assertEquals(PreconditionResult.Status.NOT_SATISFIED, rule.checkPreconditions(power, RewriteContext.empty()));
    }

    @Test
    void integerDecimalMixRetainsExactDecimalRepresentation() {
        MathExpression expression = binary(BinaryOperator.ADD, integer(2),
                new NumericLiteral(DecimalValue.of("0.50")));
        assertEquals(new NumericLiteral(DecimalValue.of("2.50")),
                rule.rewrite(expression, RewriteContext.empty()));
    }

    private static NumericLiteral integer(long value) {
        return new NumericLiteral(IntegerValue.of(value));
    }

    private static BinaryExpression binary(BinaryOperator operator, MathExpression left, MathExpression right) {
        return new BinaryExpression(operator, left, right);
    }
}
