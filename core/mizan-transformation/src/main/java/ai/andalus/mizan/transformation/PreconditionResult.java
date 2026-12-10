package ai.andalus.mizan.transformation;

import java.util.Objects;

/** Three-valued result: unknown preconditions must never be treated as satisfied. */
public record PreconditionResult(Status status, String explanation) {
    public enum Status {
        SATISFIED,
        NOT_SATISFIED,
        UNKNOWN
    }

    public PreconditionResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(explanation, "explanation");
        if (explanation.isBlank()) {
            throw new IllegalArgumentException("explanation must not be blank");
        }
    }

    public static PreconditionResult satisfied(String explanation) {
        return new PreconditionResult(Status.SATISFIED, explanation);
    }

    public static PreconditionResult notSatisfied(String explanation) {
        return new PreconditionResult(Status.NOT_SATISFIED, explanation);
    }

    public static PreconditionResult unknown(String explanation) {
        return new PreconditionResult(Status.UNKNOWN, explanation);
    }
}
