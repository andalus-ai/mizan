package ai.andalus.mizan.transformation;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNotSame;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.BinaryOperator;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.expression.UnaryExpression;
import ai.andalus.mizan.math.ir.expression.UnaryOperator;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import org.junit.jupiter.api.Test;

class MathExpressionTransformerTest {
    @Test
    void preservesOriginalTreeWhenNoNodeChanges() {
        var expression = new BinaryExpression(
                BinaryOperator.ADD,
                new SymbolExpression(new SymbolId("x")),
                new NumericLiteral(IntegerValue.of(1)));

        MathExpression transformed = new MathExpressionTransformer() { }.transform(expression);

        assertSame(expression, transformed);
        assertSame(expression.left(), ((BinaryExpression) transformed).left());
    }

    @Test
    void rebuildsOnlyChangedPath() {
        var x = new SymbolExpression(new SymbolId("x"));
        var unchanged = new NumericLiteral(IntegerValue.of(4));
        var expression = new BinaryExpression(
                BinaryOperator.ADD,
                new UnaryExpression(UnaryOperator.NEGATE, x),
                unchanged);

        MathExpressionTransformer transformer = new MathExpressionTransformer() {
            @Override
            public MathExpression visitSymbolExpression(SymbolExpression symbol, Void ignored) {
                return symbol.symbolId().equals(new SymbolId("x"))
                        ? new SymbolExpression(new SymbolId("y")) : symbol;
            }
        };

        var transformed = (BinaryExpression) transformer.transform(expression);
        assertNotSame(expression, transformed);
        assertNotSame(expression.left(), transformed.left());
        assertSame(unchanged, transformed.right());
        var transformedUnary = (UnaryExpression) transformed.left();
        assertNotSame(x, transformedUnary.operand());
    }
}
