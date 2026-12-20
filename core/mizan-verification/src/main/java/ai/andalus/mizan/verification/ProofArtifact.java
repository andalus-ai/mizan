package ai.andalus.mizan.verification;

import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import ai.andalus.mizan.math.ir.provenance.ArtifactId;
import ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import java.util.Objects;
import java.util.Optional;

/**
 * Reproducibility artifact associated with a successful proof check.
 *
 * <p>The payload is provider-defined (for example, the exact Lean source
 * submitted to Lean). Possessing this artifact alone does not independently
 * establish validity; the verification result records which provider checked
 * it. The result also checks that the artifact retains the exact requested
 * proposition and assumptions.</p>
 */
public record ProofArtifact(
        ArtifactId artifactId,
        Proposition proposition,
        AssumptionSet assumptions,
        String mediaType,
        String content,
        String providerId,
        Optional<String> toolchainVersion,
        Optional<ArtifactProvenance> provenance) {

    public ProofArtifact {
        Objects.requireNonNull(artifactId, "artifactId");
        Objects.requireNonNull(proposition, "proposition");
        Objects.requireNonNull(assumptions, "assumptions");
        mediaType = requireText(mediaType, "mediaType");
        content = requireText(content, "content");
        providerId = requireText(providerId, "providerId");
        toolchainVersion = Objects.requireNonNull(toolchainVersion, "toolchainVersion");
        toolchainVersion.ifPresent(value -> requireText(value, "toolchainVersion"));
        provenance = Objects.requireNonNull(provenance, "provenance");
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
