package ai.andalus.mizan.lean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import ai.andalus.mizan.verification.VerificationRequest;
import ai.andalus.mizan.verification.VerificationStatus;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LeanVerificationProviderTest {

    private static final VerificationRequest REQUEST =
            new VerificationRequest(TruthProposition.TRUE);

    private static LeanSourceFormalizer formalizer() {
        return request -> new LeanSource(
                "goal",
                "theorem goal : True := by trivial");
    }

    private static LeanVerificationProvider provider(
            LeanProcessRunner runner,
            LeanSourceFormalizer formalizer) {
        return new LeanVerificationProvider(
                new LeanToolchain(Path.of("lean")),
                formalizer,
                runner);
    }

    @Test
    void acceptedProofProducesArtifactBoundToRequest() {
        var provider = provider(
                (executable, source, timeout) -> {
                    assertTrue(source.contains("#print axioms goal"));
                    assertTrue(timeout.equals(Duration.ofSeconds(30)));
                    return new LeanProcessResult(
                            0, "axioms: [propext, Classical.choice]", false,
                            Duration.ofMillis(10));
                },
                formalizer());

        var result = provider.verify(REQUEST);

        assertEquals(VerificationStatus.PROVED, result.status());
        assertTrue(result.proofArtifact().isPresent());
        assertEquals(REQUEST.proposition(),
                result.proofArtifact().orElseThrow().proposition());
        assertEquals(REQUEST.assumptions(),
                result.proofArtifact().orElseThrow().assumptions());
        assertTrue(result.proofArtifact().orElseThrow().content()
                .contains("#print axioms goal"));
    }

    @Test
    void theoremWithoutAxiomsIsAccepted() {
        var provider = provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(0, "axioms: []", false, Duration.ZERO),
                formalizer());

        assertEquals(VerificationStatus.PROVED, provider.verify(REQUEST).status());
    }

    @Test
    void unapprovedAxiomDoesNotProduceProvedResult() {
        var provider = provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(0, "axioms: [propext, User.assumption]",
                                false, Duration.ZERO),
                formalizer());

        var result = provider.verify(REQUEST);

        assertEquals(VerificationStatus.NOT_PROVED, result.status());
        assertEquals("LEAN_UNAPPROVED_AXIOMS",
                result.diagnostics().getFirst().code());
        assertTrue(result.proofArtifact().isEmpty());
    }

    @Test
    void sorryAxiomIsRejectedByDefaultTrustPolicy() {
        var provider = provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(0, "axioms: [sorryAx]",
                                false, Duration.ZERO),
                formalizer());

        assertEquals(VerificationStatus.NOT_PROVED, provider.verify(REQUEST).status());
    }

    @Test
    void nonzeroLeanExitMeansGoalWasNotProved() {
        var provider = provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(1, "type mismatch", false, Duration.ZERO),
                formalizer());

        assertEquals(VerificationStatus.NOT_PROVED, provider.verify(REQUEST).status());
    }

    @Test
    void timeoutIsInconclusive() {
        var provider = provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(-1, "", true, Duration.ofSeconds(1)),
                formalizer());

        var result = provider.verify(REQUEST.withTimeout(Duration.ofMillis(50)));

        assertEquals(VerificationStatus.INCONCLUSIVE, result.status());
        assertEquals("LEAN_TIMEOUT", result.diagnostics().getFirst().code());
    }

    @Test
    void missingAxiomReportIsInconclusiveRatherThanTrusted() {
        var provider = provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(0, "Lean completed", false, Duration.ZERO),
                formalizer());

        assertEquals(VerificationStatus.INCONCLUSIVE, provider.verify(REQUEST).status());
    }

    @Test
    void unsupportedFormalizationIsReportedSeparately() {
        var provider = provider(
                (executable, source, timeout) -> {
                    throw new AssertionError("Lean must not be launched");
                },
                request -> {
                    throw new UnsupportedOperationException("Unsupported proposition shape");
                });

        assertEquals(VerificationStatus.UNSUPPORTED, provider.verify(REQUEST).status());
    }

    @Test
    void processLaunchFailureIsFailed() {
        var provider = provider(
                (executable, source, timeout) -> {
                    throw new IOException("Lean executable not found");
                },
                formalizer());

        assertEquals(VerificationStatus.FAILED, provider.verify(REQUEST).status());
    }

    @Test
    void providerIdentityIsStable() {
        assertEquals("lean4", provider(
                (executable, source, timeout) ->
                        new LeanProcessResult(0, "axioms: []", false, Duration.ZERO),
                formalizer()).providerId());
    }
}
