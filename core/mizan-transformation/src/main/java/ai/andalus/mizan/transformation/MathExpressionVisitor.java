package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.FunctionCallExpression;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolExpression;
import ai.andalus.mizan.math.ir.expression.UnaryExpression;
import java.util.Objects;

/**
 * Read-only, context-aware traversal contract for Math IR expressions.
 *
 * @param <R> visitor result type
 * @param <C> caller-supplied traversal context type
 */
public interface MathExpressionVisitor<R, C> {
    default R visit(MathExpression expression, C context) {
        Objects.requireNonNull(expression, "expression");
        if (expression instanceof NumericLiteral literal) {
            return visitNumericLiteral(literal, context);
        }
        if (expression instanceof SymbolExpression symbol) {
            return visitSymbolExpression(symbol, context);
        }
        if (expression instanceof UnaryExpression unary) {
            return visitUnaryExpression(unary, context);
        }
        if (expression instanceof BinaryExpression binary) {
            return visitBinaryExpression(binary, context);
        }
        if (expression instanceof FunctionCallExpression call) {
            return visitFunctionCallExpression(call, context);
        }
        throw new IllegalArgumentException(
                "Unsupported Math IR expression: " + expression.getClass().getName());
    }

    R visitNumericLiteral(NumericLiteral expression, C context);

    R visitSymbolExpression(SymbolExpression expression, C context);

    R visitUnaryExpression(UnaryExpression expression, C context);

    R visitBinaryExpression(BinaryExpression expression, C context);

    R visitFunctionCallExpression(FunctionCallExpression expression, C context);
}
