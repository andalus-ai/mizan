package ai.andalus.mizan.math.ir.provenance;

import java.util.Objects;

/**
 * Half-open range [start, end) in a specific source representation.
 * Offsets are zero-based; the unit must be chosen to match that representation.
 */
public record SourceSpan(long start, long end, OffsetUnit unit) {
    public SourceSpan {
        if (start < 0 || end < start) {
            throw new IllegalArgumentException("Source span must be a non-negative, ordered range");
        }
        Objects.requireNonNull(unit, "unit");
    }
}
