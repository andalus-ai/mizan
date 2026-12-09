package ai.andalus.mizan.math.ir.assumption;

import ai.andalus.mizan.math.ir.proposition.Proposition;
import java.util.Objects;
import java.util.Optional;

/**
 * A proposition accepted as a premise for a reasoning task.
 *
 * <p>An assumption is not a theorem and carries no claim of proof.</p>
 */
public record Assumption(
        AssumptionId id,
        Proposition proposition,
        Optional<String> description) {

    public Assumption {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(proposition, "proposition");
        description = Objects.requireNonNull(description, "description");
        description.ifPresent(value -> {
            if (value.isBlank()) {
                throw new IllegalArgumentException("description must not be blank");
            }
        });
    }

    public Assumption(AssumptionId id, Proposition proposition) {
        this(id, proposition, Optional.empty());
    }
}
