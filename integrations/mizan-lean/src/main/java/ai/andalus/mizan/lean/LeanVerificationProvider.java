package ai.andalus.mizan.lean;

import ai.andalus.mizan.math.ir.provenance.ArtifactId;
import ai.andalus.mizan.verification.ProofArtifact;
import ai.andalus.mizan.verification.VerificationDiagnostic;
import ai.andalus.mizan.verification.VerificationDiagnosticSeverity;
import ai.andalus.mizan.verification.VerificationProvider;
import ai.andalus.mizan.verification.VerificationRequest;
import ai.andalus.mizan.verification.VerificationResult;
import ai.andalus.mizan.verification.VerificationStatus;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Process-based Lean 4 verification provider.
 *
 * <p>A caller-supplied formalizer produces the theorem and proof source. This
 * provider checks that source with the configured Lean executable and inspects
 * the theorem's axiom dependencies before returning {@code PROVED}.</p>
 */
public final class LeanVerificationProvider implements VerificationProvider {

    public static final String PROVIDER_ID = "lean4";

    private static final Pattern AXIOMS =
            Pattern.compile("axioms:\\s*\\[([^\\]]*)\\]");

    private final LeanToolchain toolchain;
    private final LeanSourceFormalizer formalizer;
    private final LeanProcessRunner processRunner;

    public LeanVerificationProvider(
            LeanToolchain toolchain,
            LeanSourceFormalizer formalizer) {
        this(toolchain, formalizer, new ProcessLeanRunner());
    }

    LeanVerificationProvider(
            LeanToolchain toolchain,
            LeanSourceFormalizer formalizer,
            LeanProcessRunner processRunner) {
        this.toolchain = java.util.Objects.requireNonNull(toolchain, "toolchain");
        this.formalizer = java.util.Objects.requireNonNull(formalizer, "formalizer");
        this.processRunner = java.util.Objects.requireNonNull(processRunner, "processRunner");
    }

    @Override
    public String providerId() {
        return PROVIDER_ID;
    }

    @Override
    public VerificationResult verify(VerificationRequest request) {
        java.util.Objects.requireNonNull(request, "request");
        long started = System.nanoTime();

        final LeanSource leanSource;
        try {
            leanSource = formalizer.formalize(request);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return result(request, VerificationStatus.CANCELLED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.WARNING,
                            "LEAN_FORMALIZATION_INTERRUPTED", "Lean formalization was interrupted.")),
                    Optional.empty(), elapsed(started));
        } catch (UnsupportedOperationException exception) {
            return result(request, VerificationStatus.UNSUPPORTED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.WARNING,
                            "LEAN_FORMALIZATION_UNSUPPORTED", message(exception))),
                    Optional.of(message(exception)), elapsed(started));
        } catch (Exception exception) {
            return result(request, VerificationStatus.FAILED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.ERROR,
                            "LEAN_FORMALIZATION_FAILED", message(exception))),
                    Optional.of(message(exception)), elapsed(started));
        }

        String marker = UUID.randomUUID().toString().replace("-", "");
        String startMarker = "MIZAN_AXIOMS_START_" + marker;
        String endMarker = "MIZAN_AXIOMS_END_" + marker;
        String checkedSource = withAxiomInspection(leanSource, startMarker, endMarker);
        Duration timeout = request.timeout().orElse(toolchain.defaultTimeout());

        final LeanProcessResult processResult;
        try {
            processResult = processRunner.run(toolchain.executable(), checkedSource, timeout);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return result(request, VerificationStatus.CANCELLED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.WARNING,
                            "LEAN_EXECUTION_INTERRUPTED", "Lean execution was interrupted.")),
                    Optional.empty(), elapsed(started));
        } catch (IOException exception) {
            return result(request, VerificationStatus.FAILED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.ERROR,
                            "LEAN_EXECUTION_FAILED", message(exception))),
                    Optional.of(message(exception)), elapsed(started));
        }

        if (processResult.timedOut()) {
            return result(request, VerificationStatus.INCONCLUSIVE, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.WARNING,
                            "LEAN_TIMEOUT", "Lean did not finish within " + timeout + ".")),
                    nonBlank(processResult.output()), elapsed(started));
        }

        if (processResult.exitCode() != 0) {
            return result(request, VerificationStatus.NOT_PROVED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.ERROR,
                            "LEAN_CHECK_FAILED", outputOrDefault(processResult.output(),
                                    "Lean exited with code " + processResult.exitCode() + "."))),
                    nonBlank(processResult.output()), elapsed(started));
        }

        var axioms = parseAxioms(processResult.output(), startMarker, endMarker);
        if (axioms.isEmpty()) {
            return result(request, VerificationStatus.INCONCLUSIVE, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.WARNING,
                            "LEAN_AXIOM_REPORT_MISSING",
                            "Lean completed, but the theorem's axiom report could not be parsed.")),
                    nonBlank(processResult.output()), elapsed(started));
        }

        var unapproved = axioms.orElseThrow().stream()
                .filter(axiom -> !toolchain.allowedAxioms().contains(axiom))
                .toList();
        if (!unapproved.isEmpty()) {
            return result(request, VerificationStatus.NOT_PROVED, Optional.empty(),
                    List.of(diagnostic(VerificationDiagnosticSeverity.ERROR,
                            "LEAN_UNAPPROVED_AXIOMS",
                            "The theorem depends on axioms outside the configured trust allowlist: "
                                    + String.join(", ", unapproved))),
                    nonBlank(processResult.output()), elapsed(started));
        }

        var artifact = new ProofArtifact(
                new ArtifactId("lean4-proof-" + UUID.randomUUID()),
                request.proposition(),
                request.assumptions(),
                "text/x-lean",
                checkedSource,
                PROVIDER_ID,
                toolchain.version(),
                request.provenance());

        return result(request, VerificationStatus.PROVED, Optional.of(artifact),
                List.of(), nonBlank(processResult.output()), elapsed(started));
    }

    private VerificationResult result(
            VerificationRequest request,
            VerificationStatus status,
            Optional<ProofArtifact> artifact,
            List<VerificationDiagnostic> diagnostics,
            Optional<String> summary,
            Duration elapsed) {
        return new VerificationResult(
                request, PROVIDER_ID, status, artifact, diagnostics, summary, elapsed);
    }

    private static String withAxiomInspection(
            LeanSource source,
            String startMarker,
            String endMarker) {
        return source.source()
                + System.lineSeparator()
                + "#eval IO.println \"" + startMarker + "\""
                + System.lineSeparator()
                + "#print axioms "
                + source.theoremName()
                + System.lineSeparator()
                + "#eval IO.println \"" + endMarker + "\""
                + System.lineSeparator();
    }

    private static Optional<List<String>> parseAxioms(
            String output,
            String startMarker,
            String endMarker) {
        int start = output.lastIndexOf(startMarker);
        if (start < 0) {
            return Optional.empty();
        }
        start += startMarker.length();
        int end = output.indexOf(endMarker, start);
        if (end < 0) {
            return Optional.empty();
        }
        String report = output.substring(start, end);
        var matcher = AXIOMS.matcher(report);
        if (!matcher.find()) {
            return Optional.empty();
        }
        String body = matcher.group(1).trim();
        if (body.isEmpty()) {
            return Optional.of(List.of());
        }
        var values = new ArrayList<String>();
        for (String value : body.split(",")) {
            String axiom = value.trim();
            if (axiom.isEmpty()) {
                return Optional.empty();
            }
            values.add(axiom);
        }
        return Optional.of(List.copyOf(values));
    }

    private static VerificationDiagnostic diagnostic(
            VerificationDiagnosticSeverity severity,
            String code,
            String message) {
        return new VerificationDiagnostic(severity, code, message);
    }

    private static Optional<String> nonBlank(String value) {
        return value == null || value.isBlank() ? Optional.empty() : Optional.of(value);
    }

    private static String outputOrDefault(String output, String fallback) {
        return output == null || output.isBlank() ? fallback : output;
    }

    private static String message(Exception exception) {
        String message = exception.getMessage();
        return message == null || message.isBlank()
                ? exception.getClass().getSimpleName()
                : message;
    }

    private static Duration elapsed(long started) {
        return Duration.ofNanos(System.nanoTime() - started);
    }
}
