package ai.andalus.mizan.math.ir.provenance;

/** Stable identity of a semantic or generated artifact within a Mizan workspace. */
public record ArtifactId(String value) {
    public ArtifactId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Artifact id must not be blank");
        }
    }
}
