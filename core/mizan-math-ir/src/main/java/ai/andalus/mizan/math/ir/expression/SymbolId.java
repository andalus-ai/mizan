package ai.andalus.mizan.math.ir.expression;

import java.util.Objects;

/** Stable semantic identity for a symbol, separate from its display name. */
public record SymbolId(String value) {

    public SymbolId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("symbol id must not be blank");
        }
    }
}
