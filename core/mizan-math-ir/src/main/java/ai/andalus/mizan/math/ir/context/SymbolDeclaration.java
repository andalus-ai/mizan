package ai.andalus.mizan.math.ir.context;

import ai.andalus.mizan.math.ir.domain.NumericDomain;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.type.MathType;
import ai.andalus.mizan.math.ir.type.ScalarType;
import java.util.Objects;
import java.util.Optional;

/** Immutable declaration of a symbol's identity, display name, type, and optional domain. */
public record SymbolDeclaration(
        SymbolId id,
        String displayName,
        MathType type,
        Optional<NumericDomain> numericDomain) {

    public SymbolDeclaration {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(type, "type");
        numericDomain = Objects.requireNonNull(numericDomain, "numericDomain");

        if (displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        if (numericDomain.isPresent()) {
            if (!(type instanceof ScalarType scalarType)) {
                throw new IllegalArgumentException("numeric domains require a scalar type");
            }
            ScalarType requiredType = numericDomain.orElseThrow().scalarType();
            if (!scalarType.canRepresent(requiredType)) {
                throw new IllegalArgumentException(
                        "declared scalar type cannot represent domain " + numericDomain.orElseThrow());
            }
        }
    }

    public SymbolDeclaration(SymbolId id, String displayName, MathType type) {
        this(id, displayName, type, Optional.empty());
    }

    public SymbolDeclaration(SymbolId id, String displayName, ScalarType type,
                              NumericDomain numericDomain) {
        this(id, displayName, type, Optional.of(Objects.requireNonNull(numericDomain, "numericDomain")));
    }
}
