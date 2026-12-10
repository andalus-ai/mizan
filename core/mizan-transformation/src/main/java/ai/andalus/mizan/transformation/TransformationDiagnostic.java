package ai.andalus.mizan.transformation;

import java.util.Objects;

/** A diagnostic associated with a deterministic expression path and rule. */
public record TransformationDiagnostic(
        TransformationDiagnosticCode code,
        String message,
        String expressionPath,
        String ruleId) {
    public TransformationDiagnostic {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(message, "message");
        Objects.requireNonNull(expressionPath, "expressionPath");
        if (message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
    }
}
