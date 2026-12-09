package ai.andalus.mizan.math.ir.provenance;

import java.util.Objects;

/** Identifies a location in a registered source document. */
public record SourceReference(SourceId sourceId, SourceSpan span) {
    public SourceReference {
        Objects.requireNonNull(sourceId, "sourceId");
        Objects.requireNonNull(span, "span");
    }
}
