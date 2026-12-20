package ai.andalus.mizan.verification;

import java.util.Objects;

/** Provider-neutral diagnostic; provider-specific codes remain opaque strings. */
public record VerificationDiagnostic(
        VerificationDiagnosticSeverity severity,
        String code,
        String message) {

    public VerificationDiagnostic {
        Objects.requireNonNull(severity, "severity");
        code = requireText(code, "code");
        message = requireText(message, "message");
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }
}
