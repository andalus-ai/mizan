package ai.andalus.mizan.math.ir.numeric;

/** A finite IEEE 754 double approximation, not an exact mathematical real. */
public record ApproximateValue(double value) implements NumericValue {

    public ApproximateValue {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("approximate value must be finite");
        }
    }
}
