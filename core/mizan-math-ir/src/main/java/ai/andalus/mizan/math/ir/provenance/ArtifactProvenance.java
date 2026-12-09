package ai.andalus.mizan.math.ir.provenance;

import java.util.List;
import java.util.Objects;

/**
 * Workspace-level lineage for an artifact.
 *
 * <p>This record deliberately does not attach identity to every expression node.
 * Node-level provenance can be added when Math IR defines node identity and
 * versioning semantics.</p>
 */
public record ArtifactProvenance(
        ArtifactId artifactId,
        List<SourceReference> sources,
        List<ArtifactId> derivedFrom) {

    public ArtifactProvenance {
        Objects.requireNonNull(artifactId, "artifactId");
        sources = List.copyOf(Objects.requireNonNull(sources, "sources"));
        derivedFrom = List.copyOf(Objects.requireNonNull(derivedFrom, "derivedFrom"));
        if (derivedFrom.contains(artifactId)) {
            throw new IllegalArgumentException("An artifact cannot directly derive from itself");
        }
    }
}
