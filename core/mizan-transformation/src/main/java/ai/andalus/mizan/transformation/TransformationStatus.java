package ai.andalus.mizan.transformation;

/** Terminal state of a bounded transformation run. */
public enum TransformationStatus {
    COMPLETED,
    MAX_PASSES_REACHED,
    MAX_STEPS_REACHED,
    CYCLE_DETECTED,
    CANCELLED
}
