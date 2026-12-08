package ai.andalus.mizan.math.ir.numeric;

import java.math.BigInteger;
import java.util.Objects;

/** An exact rational number stored in canonical reduced form. */
public record RationalValue(BigInteger numerator, BigInteger denominator)
        implements NumericValue {

    public RationalValue {
        Objects.requireNonNull(numerator, "numerator");
        Objects.requireNonNull(denominator, "denominator");
        if (denominator.signum() == 0) {
            throw new IllegalArgumentException("denominator must not be zero");
        }

        if (denominator.signum() < 0) {
            numerator = numerator.negate();
            denominator = denominator.negate();
        }

        BigInteger gcd = numerator.gcd(denominator);
        numerator = numerator.divide(gcd);
        denominator = denominator.divide(gcd);
    }

    public static RationalValue of(long numerator, long denominator) {
        return new RationalValue(
                BigInteger.valueOf(numerator),
                BigInteger.valueOf(denominator));
    }
}
