package ai.andalus.mizan.transformation;

/** Stable categories for skipped rewrites and bounded-execution outcomes. */
public enum TransformationDiagnosticCode {
    PRECONDITION_NOT_SATISFIED,
    PRECONDITION_UNKNOWN,
    MAX_PASSES_REACHED,
    MAX_STEPS_REACHED,
    CYCLE_DETECTED,
    CANCELLED
}
