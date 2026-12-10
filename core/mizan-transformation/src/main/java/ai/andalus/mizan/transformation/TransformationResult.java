package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Immutable result, diagnostics, trace, and optional artifact lineage. */
public record TransformationResult(
        MathExpression expression,
        TransformationStatus status,
        List<TransformationStep> trace,
        List<TransformationDiagnostic> diagnostics,
        Optional<ArtifactProvenance> provenance) {
    public TransformationResult {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(status, "status");
        trace = List.copyOf(Objects.requireNonNull(trace, "trace"));
        diagnostics = List.copyOf(Objects.requireNonNull(diagnostics, "diagnostics"));
        Objects.requireNonNull(provenance, "provenance");
    }

    public TransformationResult(
            MathExpression expression,
            TransformationStatus status,
            List<TransformationStep> trace,
            List<TransformationDiagnostic> diagnostics) {
        this(expression, status, trace, diagnostics, Optional.empty());
    }

    public boolean completed() {
        return status == TransformationStatus.COMPLETED;
    }
}
