package ai.andalus.mizan.math.ir.numeric;

/**
 * A mathematical numeric value, independent of its eventual computation representation.
 *
 * <p>Exact values and approximate floating-point values are deliberately distinct.</p>
 */
public sealed interface NumericValue
        permits IntegerValue, RationalValue, DecimalValue, ApproximateValue {
}
