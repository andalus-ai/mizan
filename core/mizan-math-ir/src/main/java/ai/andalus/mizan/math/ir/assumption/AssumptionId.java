package ai.andalus.mizan.math.ir.assumption;

import java.util.Objects;

/** Stable identity for an assumption within a mathematical document or context. */
public record AssumptionId(String value) {
    public AssumptionId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("assumption id must not be blank");
        }
    }
}
