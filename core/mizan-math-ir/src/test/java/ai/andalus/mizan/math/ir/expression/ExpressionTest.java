package ai.andalus.mizan.math.ir.expression;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExpressionTest {

    @Test
    void constructsBinaryExpression() {
        MathExpression expression = new BinaryExpression(
                BinaryOperator.ADD,
                new SymbolExpression(new SymbolId("x")),
                new NumericLiteral(IntegerValue.of(1)));

        assertEquals(BinaryOperator.ADD,
                ((BinaryExpression) expression).operator());
    }

    @Test
    void functionArgumentsAreDefensivelyCopied() {
        List<MathExpression> arguments = new ArrayList<>();
        arguments.add(new NumericLiteral(IntegerValue.of(2)));

        FunctionCallExpression expression =
                new FunctionCallExpression(new SymbolId("f"), arguments);

        arguments.clear();

        assertEquals(1, expression.arguments().size());
    }

    @Test
    void rejectsBlankSymbolIds() {
        assertThrows(IllegalArgumentException.class, () -> new SymbolId(" "));
    }
}
