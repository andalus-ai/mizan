package ai.andalus.mizan.verification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import ai.andalus.mizan.math.ir.provenance.ArtifactId;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class VerificationResultTest {

    private static final VerificationRequest REQUEST =
            new VerificationRequest(TruthProposition.TRUE);

    private static ProofArtifact artifact(String providerId) {
        return new ProofArtifact(
                new ArtifactId("proof-1"),
                TruthProposition.TRUE,
                AssumptionSet.empty(),
                "text/plain",
                "provider proof payload",
                providerId,
                Optional.of("1.0"),
                Optional.empty());
    }

    @Test
    void provedResultRetainsRequestAndMatchingProofArtifact() {
        var proof = artifact("test-provider");
        var result = new VerificationResult(
                REQUEST, "test-provider", VerificationStatus.PROVED,
                Optional.of(proof), List.of(), Optional.of("accepted"),
                Duration.ofMillis(12));

        assertEquals(REQUEST, result.request());
        assertEquals(VerificationStatus.PROVED, result.status());
        assertEquals(Optional.of(proof), result.proofArtifact());
    }

    @Test
    void provedResultCannotOmitArtifact() {
        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                REQUEST, "test-provider", VerificationStatus.PROVED, Optional.empty(),
                List.of(), Optional.empty(), Duration.ZERO));
    }

    @Test
    void nonProvedResultCannotCarryProofArtifact() {
        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                REQUEST, "test-provider", VerificationStatus.NOT_PROVED,
                Optional.of(artifact("test-provider")), List.of(),
                Optional.empty(), Duration.ZERO));
    }

    @Test
    void proofArtifactMustBelongToResultProvider() {
        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                REQUEST, "test-provider", VerificationStatus.PROVED,
                Optional.of(artifact("another-provider")), List.of(),
                Optional.empty(), Duration.ZERO));
    }

    @Test
    void proofArtifactMustMatchExactRequestGoal() {
        var wrongGoal = new ProofArtifact(
                new ArtifactId("proof-2"),
                TruthProposition.FALSE,
                AssumptionSet.empty(),
                "text/plain",
                "payload",
                "test-provider",
                Optional.empty(),
                Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                REQUEST, "test-provider", VerificationStatus.PROVED,
                Optional.of(wrongGoal), List.of(), Optional.empty(), Duration.ZERO));
    }

    @Test
    void diagnosticsAreDefensivelyCopied() {
        var diagnostics = new java.util.ArrayList<VerificationDiagnostic>();
        diagnostics.add(new VerificationDiagnostic(
                VerificationDiagnosticSeverity.WARNING, "W001", "warning"));

        var result = new VerificationResult(
                REQUEST, "test-provider", VerificationStatus.INCONCLUSIVE,
                Optional.empty(), diagnostics, Optional.empty(), Duration.ZERO);
        diagnostics.clear();

        assertEquals(1, result.diagnostics().size());
    }
}
