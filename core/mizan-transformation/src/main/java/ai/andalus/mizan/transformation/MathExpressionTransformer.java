package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.FunctionCallExpression;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.UnaryExpression;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Immutable structural transformer. Implementations override only the nodes
 * they need to change; default methods recursively transform children and
 * preserve the original node instance when no child changed.
 */
public interface MathExpressionTransformer
        extends MathExpressionVisitor<MathExpression, Void> {

    default MathExpression transform(MathExpression expression) {
        return visit(expression, null);
    }

    @Override
    default MathExpression visitNumericLiteral(NumericLiteral expression, Void ignored) {
        return expression;
    }

    @Override
    default MathExpression visitSymbolExpression(SymbolExpression expression, Void ignored) {
        return expression;
    }

    @Override
    default MathExpression visitUnaryExpression(UnaryExpression expression, Void ignored) {
        MathExpression operand = transform(expression.operand());
        return operand == expression.operand()
                ? expression : new UnaryExpression(expression.operator(), operand);
    }

    @Override
    default MathExpression visitBinaryExpression(BinaryExpression expression, Void ignored) {
        MathExpression left = transform(expression.left());
        MathExpression right = transform(expression.right());
        return left == expression.left() && right == expression.right()
                ? expression : new BinaryExpression(expression.operator(), left, right);
    }

    @Override
    default MathExpression visitFunctionCallExpression(
            FunctionCallExpression expression, Void ignored) {
        List<MathExpression> transformed = new ArrayList<>(expression.arguments().size());
        boolean changed = false;
        for (MathExpression argument : expression.arguments()) {
            MathExpression next = transform(argument);
            transformed.add(Objects.requireNonNull(next, "transformed argument"));
            changed |= next != argument;
        }
        return changed
                ? new FunctionCallExpression(expression.function(), transformed)
                : expression;
    }
}
