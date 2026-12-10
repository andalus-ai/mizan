package ai.andalus.mizan.transformation;

/** Deterministic execution bounds for a transformation pipeline. */
public record TransformationOptions(int maxPasses, int maxSteps) {
    public TransformationOptions {
        if (maxPasses < 1) {
            throw new IllegalArgumentException("maxPasses must be positive");
        }
        if (maxSteps < 1) {
            throw new IllegalArgumentException("maxSteps must be positive");
        }
    }

    public static TransformationOptions defaults() {
        return new TransformationOptions(32, 10_000);
    }
}
