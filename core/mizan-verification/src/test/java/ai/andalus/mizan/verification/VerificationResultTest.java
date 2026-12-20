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

    @Test
    void provedResultRequiresMatchingProofArtifact() {
        var artifact = new ProofArtifact(
                new ArtifactId("proof-1"),
                TruthProposition.TRUE,
                AssumptionSet.empty(),
                "text/plain",
                "provider proof payload",
                "test-provider",
                Optional.of("1.0"),
                Optional.empty());

        var result = new VerificationResult(
                "test-provider",
                VerificationStatus.PROVED,
                Optional.of(artifact),
                List.of(),
                Optional.of("accepted"),
                Duration.ofMillis(12));

        assertEquals(VerificationStatus.PROVED, result.status());
        assertEquals(Optional.of(artifact), result.proofArtifact());
    }

    @Test
    void provedResultCannotOmitArtifact() {
        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                "test-provider", VerificationStatus.PROVED, Optional.empty(),
                List.of(), Optional.empty(), Duration.ZERO));
    }

    @Test
    void nonProvedResultCannotCarryProofArtifact() {
        var artifact = new ProofArtifact(
                new ArtifactId("proof-1"),
                TruthProposition.TRUE,
                AssumptionSet.empty(),
                "text/plain",
                "payload",
                "test-provider",
                Optional.empty(),
                Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                "test-provider", VerificationStatus.NOT_PROVED, Optional.of(artifact),
                List.of(), Optional.empty(), Duration.ZERO));
    }

    @Test
    void proofArtifactMustBelongToResultProvider() {
        var artifact = new ProofArtifact(
                new ArtifactId("proof-1"),
                TruthProposition.TRUE,
                AssumptionSet.empty(),
                "text/plain",
                "payload",
                "another-provider",
                Optional.empty(),
                Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> new VerificationResult(
                "test-provider", VerificationStatus.PROVED, Optional.of(artifact),
                List.of(), Optional.empty(), Duration.ZERO));
    }

    @Test
    void diagnosticsAreDefensivelyCopied() {
        var diagnostics = new java.util.ArrayList<VerificationDiagnostic>();
        diagnostics.add(new VerificationDiagnostic(
                VerificationDiagnosticSeverity.WARNING, "W001", "warning"));

        var result = new VerificationResult(
                "test-provider", VerificationStatus.INCONCLUSIVE, Optional.empty(),
                diagnostics, Optional.empty(), Duration.ZERO);
        diagnostics.clear();

        assertEquals(1, result.diagnostics().size());
    }
}
