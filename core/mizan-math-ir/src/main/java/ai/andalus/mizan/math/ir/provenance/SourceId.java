package ai.andalus.mizan.math.ir.provenance;

/** Stable identity of an input source within a Mizan workspace. */
public record SourceId(String value) {
    public SourceId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Source id must not be blank");
        }
    }
}
