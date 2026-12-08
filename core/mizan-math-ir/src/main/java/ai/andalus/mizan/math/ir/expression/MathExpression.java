package ai.andalus.mizan.math.ir.expression;

/** Root of the immutable, engine-neutral mathematical expression model. */
public sealed interface MathExpression
        permits NumericLiteral, SymbolExpression, UnaryExpression,
                BinaryExpression, FunctionCallExpression {
}
