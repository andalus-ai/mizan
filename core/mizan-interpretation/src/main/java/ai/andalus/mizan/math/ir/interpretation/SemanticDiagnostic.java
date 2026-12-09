package ai.andalus.mizan.math.ir.interpretation;

import java.util.Objects;

/** A diagnostic produced while checking mathematical meaning and types. */
public record SemanticDiagnostic(
        DiagnosticSeverity severity,
        DiagnosticCode code,
        String message) {
    public SemanticDiagnostic {
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(code, "code");
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
    }
}
