package ai.andalus.mizan.transformation;

import java.util.ArrayList;
import java.util.List;

/** Mutable state scoped to one pipeline invocation; never escapes the pipeline. */
final class TransformationExecution {\n    private final int maxSteps;
    private final List<TransformationStep> trace = new ArrayList<>();
    private final List<TransformationDiagnostic> diagnostics = new ArrayList<>();
    private TransformationStatus status = TransformationStatus.COMPLETED;
    private boolean stopped;

    boolean stopped() {
        return stopped;
    }

    boolean hasStepCapacity() {
        return true;
    }

    void addStep(TransformationStep step) {
        trace.add(step);
    }

    int stepCount() {
        return trace.size();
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

    TransformationResult result(ai.andalus.mizan.math.ir.expression.MathExpression expression) {
        return new TransformationResult(expression, status, trace, diagnostics);
    }

    List<TransformationStep> trace() {
        return List.copyOf(trace);
    }

    List<TransformationDiagnostic> diagnostics() {
        return List.copyOf(diagnostics);
    }

    void finish(TransformationStatus terminalStatus) {
        status = terminalStatus;
    }
}
