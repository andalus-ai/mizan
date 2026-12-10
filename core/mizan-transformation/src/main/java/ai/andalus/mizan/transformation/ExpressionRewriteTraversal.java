package ai.andalus.mizan.transformation;

import ai.andalus.mizan.math.ir.expression.BinaryExpression;
import ai.andalus.mizan.math.ir.expression.FunctionCallExpression;
import ai.andalus.mizan.math.ir.expression.MathExpression;
import ai.andalus.mizan.math.ir.expression.UnaryExpression;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;

/** Post-order structural traversal used by {@link TransformationPipeline}. */
final class ExpressionRewriteTraversal {
    private final List<RewriteRule> rules;
    private final RewriteContext context;
    private final int pass;
    private final BooleanSupplier cancellationRequested;
    private final TransformationExecution execution;

    ExpressionRewriteTraversal(
            List<RewriteRule> rules,
            RewriteContext context,
            int pass,
            BooleanSupplier cancellationRequested,
            TransformationExecution execution) {
        this.rules = rules;
        this.context = context;
        this.pass = pass;
        this.cancellationRequested = cancellationRequested;
        this.execution = execution;
    }

    MathExpression rewrite(MathExpression expression, String path) {
        if (execution.stopped()) {
            return expression;
        }
        if (cancellationRequested.getAsBoolean()) {
            execution.stop(TransformationStatus.CANCELLED,
                    TransformationDiagnosticCode.CANCELLED,
                    "Transformation was cancelled", path, null);
            return expression;
        }

        MathExpression current = expression;
        if (expression instanceof UnaryExpression unary) {
            MathExpression operand = rewrite(unary.operand(), path + ".operand");
            if (operand != unary.operand()) {
                current = new UnaryExpression(unary.operator(), operand);
            }
        } else if (expression instanceof BinaryExpression binary) {
            MathExpression left = rewrite(binary.left(), path + ".left");
            MathExpression right = rewrite(binary.right(), path + ".right");
            if (left != binary.left() || right != binary.right()) {
                current = new BinaryExpression(binary.operator(), left, right);
            }
        } else if (expression instanceof FunctionCallExpression call) {
            List<MathExpression> arguments = new ArrayList<>(call.arguments().size());
            boolean changed = false;
            for (int i = 0; i < call.arguments().size(); i++) {
                MathExpression original = call.arguments().get(i);
                MathExpression next = rewrite(original, path + ".arguments[" + i + "]");
                arguments.add(next);
                changed |= next != original;
                if (execution.stopped()) {
                    break;
                }
            }
            if (changed) {
                // If cancellation stopped midway, retain all untouched arguments.
                for (int i = arguments.size(); i < call.arguments().size(); i++) {
                    arguments.add(call.arguments().get(i));
                }
                current = new FunctionCallExpression(call.function(), arguments);
            }
        }

        if (execution.stopped()) {
            return current;
        }
        for (RewriteRule rule : rules) {
            if (execution.stopped()) {
                break;
            }
            if (cancellationRequested.getAsBoolean()) {
                execution.stop(TransformationStatus.CANCELLED,
                        TransformationDiagnosticCode.CANCELLED,
                        "Transformation was cancelled", path, rule.id());
                break;
            }
            if (!rule.matches(current)) {
                continue;
            }
            if (!execution.hasStepCapacity()) {
                execution.stop(TransformationStatus.MAX_STEPS_REACHED,
                        TransformationDiagnosticCode.MAX_STEPS_REACHED,
                        "Transformation step limit reached", path, rule.id());
                break;
            }
            PreconditionResult precondition = Objects.requireNonNull(
                    rule.checkPreconditions(current, context), "precondition result");
            if (precondition.status() != PreconditionResult.Status.SATISFIED) {
                TransformationDiagnosticCode code =
                        precondition.status() == PreconditionResult.Status.UNKNOWN
                                ? TransformationDiagnosticCode.PRECONDITION_UNKNOWN
                                : TransformationDiagnosticCode.PRECONDITION_NOT_SATISFIED;
                execution.addDiagnostic(new TransformationDiagnostic(
                        code, precondition.explanation(), path, rule.id()));
                continue;
            }
            MathExpression replacement = Objects.requireNonNull(
                    rule.rewrite(current, context), "rewrite result");
            if (!current.equals(replacement)) {
                execution.addStep(new TransformationStep(
                        pass, rule.id(), path, current, replacement));
                return replacement;
            }
        }
        return current;
    }
}
