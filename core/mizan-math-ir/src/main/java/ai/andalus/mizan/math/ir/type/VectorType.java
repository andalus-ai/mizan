package ai.andalus.mizan.math.ir.type;

import java.util.Objects;

/** A fixed-dimension vector whose elements have a scalar type. */
public record VectorType(int dimension, ScalarType elementType) implements MathType {

    public VectorType {
        if (dimension <= 0) {
            throw new IllegalArgumentException("vector dimension must be positive");
        }
        Objects.requireNonNull(elementType, "elementType");
    }
}
