package ai.andalus.mizan.math.ir.numeric;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class RationalValueTest {

    @Test
    void reducesFractionToCanonicalForm() {
        RationalValue value = RationalValue.of(6, -8);

        assertEquals(BigInteger.valueOf(-3), value.numerator());
        assertEquals(BigInteger.valueOf(4), value.denominator());
    }

    @Test
    void rejectsZeroDenominator() {
        assertThrows(IllegalArgumentException.class, () -> RationalValue.of(1, 0));
    }

    @Test
    void canonicalizesZero() {
        RationalValue value = RationalValue.of(0, -12);

        assertEquals(BigInteger.ZERO, value.numerator());
        assertEquals(BigInteger.ONE, value.denominator());
    }
}
