package ai.andalus.mizan.math.ir.numeric;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * An exact base-10 decimal value.
 *
 * <p>This is not a binary floating-point approximation. Its scale and decimal value
 * are retained as supplied.</p>
 */
public record DecimalValue(BigDecimal value) implements NumericValue {

    public DecimalValue {
        Objects.requireNonNull(value, "value");
    }

    public static DecimalValue of(String value) {
        return new DecimalValue(new BigDecimal(value));
    }
}
