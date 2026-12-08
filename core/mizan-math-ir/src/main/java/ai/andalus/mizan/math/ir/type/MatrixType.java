package ai.andalus.mizan.math.ir.type;

import java.util.Objects;

/** A fixed-shape matrix whose elements have a scalar type. */
public record MatrixType(int rows, int columns, ScalarType elementType) implements MathType {

    public MatrixType {
        if (rows <= 0) {
            throw new IllegalArgumentException("matrix rows must be positive");
        }
        if (columns <= 0) {
            throw new IllegalArgumentException("matrix columns must be positive");
        }
        Objects.requireNonNull(elementType, "elementType");
    }
}
