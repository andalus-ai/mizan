package ai.andalus.mizan.math.ir.domain;

import ai.andalus.mizan.math.ir.type.ScalarType;

/**
 * Common number-system domains, ordered by mathematical inclusion:
 * natural numbers, integers, rationals, reals, and complex numbers.
 */
public enum NumericDomain {
    NATURAL,
    INTEGER,
    RATIONAL,
    REAL,
    COMPLEX;

    /** Returns whether every value in this domain also belongs to {@code other}. */
    public boolean isSubsetOf(NumericDomain other) {
        return ordinal() <= other.ordinal();
    }

    /** Returns the least listed numeric domain containing both domains. */
    public NumericDomain join(NumericDomain other) {
        return ordinal() >= other.ordinal() ? this : other;
    }

    /**
     * Returns the scalar representation capable of carrying values from this
     * domain. This is a type-level upper bound, not a claim that every value
     * of that scalar type belongs to this domain.
     */
    public ScalarType scalarType() {
        return switch (this) {
            case NATURAL, INTEGER -> ScalarType.INTEGER;
            case RATIONAL -> ScalarType.RATIONAL;
            case REAL -> ScalarType.REAL;
            case COMPLEX -> ScalarType.COMPLEX;
        };
    }
}
