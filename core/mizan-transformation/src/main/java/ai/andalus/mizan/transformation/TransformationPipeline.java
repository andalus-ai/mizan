package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;

/**
 * Deterministic, bounded, post-order expression rewrite pipeline.
 *
 * <p>Rules run in declaration order. Each node accepts at most one successful
 * rewrite per pass; later passes revisit the resulting tree until it stabilizes
 * or an execution bound, cancellation request, or cycle is encountered.</p>
 */
public final class TransformationPipeline {
    private final List<RewriteRule> rules;
    private final TransformationOptions options;

    public TransformationPipeline(List<RewriteRule> rules, TransformationOptions options) {
        this.rules = List.copyOf(Objects.requireNonNull(rules, "rules"));
        this.options = Objects.requireNonNull(options, "options");
        var ids = new HashSet<String>();
        for (RewriteRule rule : this.rules) {
            Objects.requireNonNull(rule, "rule");
            String id = Objects.requireNonNull(rule.id(), "rule id");
            if (id.isBlank()) {
                throw new IllegalArgumentException("rule id must not be blank");
            }
            if (!ids.add(id)) {
                throw new IllegalArgumentException("duplicate rewrite rule id: " + id);
            }
        }
    }

    public TransformationPipeline(List<RewriteRule> rules) {
        this(rules, TransformationOptions.defaults());
    }

    public TransformationResult apply(MathExpression expression) {
        return apply(expression, RewriteContext.empty(), () -> false);
    }

    public TransformationResult apply(MathExpression expression, RewriteContext context) {
        return apply(expression, context, () -> false);
    }

    public TransformationResult apply(TransformationRequest request) {
        return apply(request, RewriteContext.empty(), () -> false);
    }

    public TransformationResult apply(
            TransformationRequest request, RewriteContext context) {
        return apply(request, context, () -> false);
    }

    public TransformationResult apply(
            TransformationRequest request,
            RewriteContext context,
            BooleanSupplier cancellationRequested) {
        Objects.requireNonNull(request, "request");
        return execute(request.expression(), context, cancellationRequested,
                request.outputProvenance());
    }

    /**
     * Applies the pipeline. The cancellation supplier is polled between node
     * visits and rule applications; callers may connect it to their own
     * cancellation mechanism without introducing a runtime dependency.
     */
    public TransformationResult apply(
            MathExpression expression,
            RewriteContext context,
            BooleanSupplier cancellationRequested) {
        return execute(expression, context, cancellationRequested, Optional.empty());
    }

    private TransformationResult execute(
            MathExpression expression,
            RewriteContext context,
            BooleanSupplier cancellationRequested,
            Optional<ArtifactProvenance> outputProvenance) {
        Objects.requireNonNull(expression, "expression");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(cancellationRequested, "cancellationRequested");
        Objects.requireNonNull(outputProvenance, "outputProvenance");

        TransformationExecution execution = new TransformationExecution(options.maxSteps());
        MathExpression current = expression;
        Set<MathExpression> seen = new HashSet<>();
        seen.add(current);

        for (int pass = 1; pass <= options.maxPasses(); pass++) {
            if (cancellationRequested.getAsBoolean()) {
                execution.stop(TransformationStatus.CANCELLED,
                        TransformationDiagnosticCode.CANCELLED,
                        "Transformation was cancelled", "$", null);
                break;
            }

            MathExpression next = new ExpressionRewriteTraversal(
                    rules, context, pass, cancellationRequested, execution)
                    .rewrite(current, "$");

            if (execution.stopped()) {
                current = next;
                break;
            }
            if (next.equals(current)) {
                current = next;
                execution.finish(TransformationStatus.COMPLETED);
                return execution.result(current, outputProvenance);
            }
            if (!seen.add(next)) {
                current = next;
                execution.stop(TransformationStatus.CYCLE_DETECTED,
                        TransformationDiagnosticCode.CYCLE_DETECTED,
                        "A previously visited expression state was produced",
                        "$", null);
                break;
            }
            current = next;
        }

        if (!execution.stopped()) {
            execution.stop(TransformationStatus.MAX_PASSES_REACHED,
                    TransformationDiagnosticCode.MAX_PASSES_REACHED,
                    "Transformation pass limit reached before reaching a fixed point",
                    "$", null);
        }
        return execution.result(current, outputProvenance);
    }
}
