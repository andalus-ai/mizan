package ai.andalus.mizan.math.ir.numeric;

import java.math.BigInteger;
import java.util.Objects;

/** An exact integer value. */
public record IntegerValue(BigInteger value) implements NumericValue {

    public IntegerValue {
        Objects.requireNonNull(value, "value");
    }

    public static IntegerValue of(long value) {
        return new IntegerValue(BigInteger.valueOf(value));
    }

    public static IntegerValue of(BigInteger value) {
        return new IntegerValue(value);
    }
}
