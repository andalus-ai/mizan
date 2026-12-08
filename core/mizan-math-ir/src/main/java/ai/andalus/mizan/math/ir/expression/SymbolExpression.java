package ai.andalus.mizan.math.ir.expression;

import java.util.Objects;

/** A reference to a declared mathematical symbol. */
public record SymbolExpression(SymbolId symbolId) implements MathExpression {

    public SymbolExpression {
        Objects.requireNonNull(symbolId, "symbolId");
    }
}
