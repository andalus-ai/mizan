package ai.andalus.mizan.math.ir.expression;

import java.util.List;
import java.util.Objects;

/** A function application with an ordered, immutable argument list. */
public record FunctionCallExpression(
        SymbolId function,
        List<MathExpression> arguments) implements MathExpression {

    public FunctionCallExpression {
        Objects.requireNonNull(function, "function");
        arguments = List.copyOf(Objects.requireNonNull(arguments, "arguments"));
        if (arguments.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("arguments must not contain null");
        }
    }
}
