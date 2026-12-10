package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Mutable state scoped to one pipeline invocation; never escapes the pipeline. */
final class TransformationExecution {
    private final int maxSteps;
    private final List<TransformationStep> trace = new ArrayList<>();
    private final List<TransformationDiagnostic> diagnostics = new ArrayList<>();
    private TransformationStatus status = TransformationStatus.COMPLETED;
    private boolean stopped;

    TransformationExecution(int maxSteps) {
        this.maxSteps = maxSteps;
    }

    boolean stopped() {
        return stopped;
    }

    boolean hasStepCapacity() {
        return trace.size() < maxSteps;
    }

    void addStep(TransformationStep step) {
        trace.add(step);
    }

    void addDiagnostic(TransformationDiagnostic diagnostic) {
        diagnostics.add(diagnostic);
    }

    void stop(
            TransformationStatus newStatus,
            TransformationDiagnosticCode code,
            String message,
            String path,
            String ruleId) {
        if (!stopped) {
            status = newStatus;
            diagnostics.add(new TransformationDiagnostic(code, message, path, ruleId));
            stopped = true;
        }
    }

    TransformationResult result(
            MathExpression expression, Optional<ArtifactProvenance> provenance) {
        return new TransformationResult(expression, status, trace, diagnostics, provenance);
    }

    void finish(TransformationStatus terminalStatus) {
        status = terminalStatus;
    }
}
