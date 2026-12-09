package ai.andalus.mizan.math.ir.interpretation;

import ai.andalus.mizan.math.ir.type.MathType;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Immutable result of analyzing one expression or proposition. */
public record SemanticAnalysisResult(
        Optional<MathType> inferredType,
        List<SemanticDiagnostic> diagnostics) {
    public SemanticAnalysisResult {
        inferredType = Objects.requireNonNull(inferredType, "inferredType");
        diagnostics = List.copyOf(Objects.requireNonNull(diagnostics, "diagnostics"));
    }

    public boolean isValid() {
        return diagnostics.stream().noneMatch(
                diagnostic -> diagnostic.severity() == DiagnosticSeverity.ERROR);
    }
}
