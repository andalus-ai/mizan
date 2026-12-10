package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import java.util.List;
import java.util.Objects;

/** Immutable result, diagnostics, and optional audit trace of a pipeline run. */
public record TransformationResult(
        MathExpression expression,
        TransformationStatus status,
        List<TransformationStep> trace,
        List<TransformationDiagnostic> diagnostics) {
    public TransformationResult {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(status, "status");
        trace = List.copyOf(Objects.requireNonNull(trace, "trace"));
        diagnostics = List.copyOf(Objects.requireNonNull(diagnostics, "diagnostics"));
    }

    public boolean completed() {
        return status == TransformationStatus.COMPLETED;
    }
}
