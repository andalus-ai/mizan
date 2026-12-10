package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.provenance.ArtifactId;
import ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A transformation input and, when provenance is tracked, the caller-assigned
 * identity for the derived output artifact.
 */
public record TransformationRequest(
        MathExpression expression,
        Optional<ArtifactProvenance> inputProvenance,
        Optional<ArtifactId> outputArtifactId) {
    public TransformationRequest {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(inputProvenance, "inputProvenance");
        Objects.requireNonNull(outputArtifactId, "outputArtifactId");
        if (inputProvenance.isPresent() != outputArtifactId.isPresent()) {
            throw new IllegalArgumentException(
                    "input provenance and output artifact id must be supplied together");
        }
        if (inputProvenance.isPresent()) {
            ArtifactId inputId = inputProvenance.orElseThrow().artifactId();
            ArtifactId outputId = outputArtifactId.orElseThrow();
            if (inputId.equals(outputId)) {
                throw new IllegalArgumentException(
                        "output artifact id must differ from input artifact id");
            }
        }
    }

    public static TransformationRequest of(MathExpression expression) {
        return new TransformationRequest(expression, Optional.empty(), Optional.empty());
    }

    public static TransformationRequest withProvenance(
            MathExpression expression,
            ArtifactProvenance inputProvenance,
            ArtifactId outputArtifactId) {
        return new TransformationRequest(
                expression, Optional.of(inputProvenance), Optional.of(outputArtifactId));
    }

    Optional<ArtifactProvenance> outputProvenance() {
        return inputProvenance.map(input -> new ArtifactProvenance(
                outputArtifactId.orElseThrow(),
                input.sources(),
                List.of(input.artifactId())));
    }
}
