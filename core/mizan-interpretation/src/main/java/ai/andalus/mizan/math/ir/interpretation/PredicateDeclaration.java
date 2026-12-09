package ai.andalus.mizan.math.ir.interpretation;

import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.type.MathType;
import java.util.List;
import java.util.Objects;

/** Signature of a predicate: an ordered list of argument types and a truth-valued result. */
public record PredicateDeclaration(
        SymbolId id,
        String displayName,
        List<MathType> argumentTypes) {
    public PredicateDeclaration {
        Objects.requireNonNull(id, "id");
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        argumentTypes = List.copyOf(Objects.requireNonNull(argumentTypes, "argumentTypes"));
    }
}
