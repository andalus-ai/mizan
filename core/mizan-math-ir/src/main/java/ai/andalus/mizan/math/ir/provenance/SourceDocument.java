package ai.andalus.mizan.math.ir.provenance;

import java.util.Objects;
import java.util.Optional;

/**
 * Describes an input source without embedding its content in the Math IR.
 * Content retrieval and retention belong to the owning workspace or application.
 */
public record SourceDocument(
        SourceId id,
        String mediaType,
        Optional<String> locator,
        Optional<String> displayName) {

    public SourceDocument {
        Objects.requireNonNull(id, "id");
        if (mediaType == null || mediaType.isBlank()) {
            throw new IllegalArgumentException("Media type must not be blank");
        }
        locator = Objects.requireNonNull(locator, "locator").map(String::trim);
        displayName = Objects.requireNonNull(displayName, "displayName").map(String::trim);
        if (locator.filter(String::isEmpty).isPresent()
                || displayName.filter(String::isEmpty).isPresent()) {
            throw new IllegalArgumentException("Optional source metadata must not be blank");
        }
    }
}
