package ai.andalus.mizan.math.ir.numeric;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ApproximateValueTest {

    @Test
    void rejectsNonFiniteValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new ApproximateValue(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new ApproximateValue(Double.POSITIVE_INFINITY));
    }
}
