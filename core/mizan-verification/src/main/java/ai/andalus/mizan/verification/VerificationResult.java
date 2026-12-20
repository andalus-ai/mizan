package ai.andalus.mizan.verification;

import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Immutable outcome, retaining the exact request that the provider evaluated. */
public record VerificationResult(
        VerificationRequest request,
        String providerId,
        VerificationStatus status,
        Optional<ProofArtifact> proofArtifact,
        List<VerificationDiagnostic> diagnostics,
        Optional<String> summary,
        Duration elapsed) {

    public VerificationResult {
        Objects.requireNonNull(request, "request");
        providerId = requireText(providerId, "providerId");
        Objects.requireNonNull(status, "status");
        proofArtifact = Objects.requireNonNull(proofArtifact, "proofArtifact");
        diagnostics = List.copyOf(Objects.requireNonNull(diagnostics, "diagnostics"));
        summary = Objects.requireNonNull(summary, "summary");
        summary.ifPresent(value -> requireText(value, "summary"));
        Objects.requireNonNull(elapsed, "elapsed");
        if (elapsed.isNegative()) {
            throw new IllegalArgumentException("elapsed must not be negative");
        }
        if (status == VerificationStatus.PROVED && proofArtifact.isEmpty()) {
            throw new IllegalArgumentException("PROVED requires a proof artifact");
        }
        if (status != VerificationStatus.PROVED && proofArtifact.isPresent()) {
            throw new IllegalArgumentException("proof artifact is only valid for PROVED results");
        }
        if (proofArtifact.isPresent()) {
            var artifact = proofArtifact.orElseThrow();
            if (!providerId.equals(artifact.providerId())) {
                throw new IllegalArgumentException(
                        "proof artifact provider must match result provider");
            }
            if (!request.proposition().equals(artifact.proposition())
                    || !request.assumptions().assumptions()
                            .equals(artifact.assumptions().assumptions())) {
                throw new IllegalArgumentException(
                        "proof artifact must be bound to the exact request proposition and assumptions");
            }
        }
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
