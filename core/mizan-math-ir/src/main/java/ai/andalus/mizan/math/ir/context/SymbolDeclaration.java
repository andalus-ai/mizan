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
        if (displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        Objects.requireNonNull(type, "type");
        numericDomain = Objects.requireNonNull(numericDomain, "numericDomain");

        if (numericDomain.isPresent()) {
            if (!(type instanceof ScalarType scalarType)) {
                throw new IllegalArgumentException(
                        "numeric domains can only constrain scalar declarations");
            }
            ScalarType carrier = numericDomain.orElseThrow().scalarType();
            if (carrier.ordinal() > scalarType.ordinal()) {
                throw new IllegalArgumentException(
                        "numeric domain " + numericDomain.orElseThrow()
                                + " is not representable by scalar type " + scalarType);
            }
        }
    }

    public SymbolDeclaration(SymbolId id, String displayName, MathType type) {
        this(id, displayName, type, Optional.empty());
    }

    public SymbolDeclaration(SymbolId id, String displayName,
                              ScalarType type, NumericDomain domain) {
        this(id, displayName, type, Optional.of(domain));
    }
}
