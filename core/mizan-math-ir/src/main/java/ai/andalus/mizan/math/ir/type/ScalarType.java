package ai.andalus.mizan.math.ir.type;

/** Fundamental scalar value types supported by the initial Math IR. */
public enum ScalarType implements MathType {
    INTEGER,
    RATIONAL,
    REAL,
    COMPLEX;

    /** Returns whether this scalar type can represent every value of {@code other}. */
    public boolean canRepresent(ScalarType other) {
        return switch (this) {
            case INTEGER -> other == INTEGER;
            case RATIONAL -> other == INTEGER || other == RATIONAL;
            case REAL -> other == INTEGER || other == RATIONAL || other == REAL;
            case COMPLEX -> true;
        };
    }
}
