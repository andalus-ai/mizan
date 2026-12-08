package ai.andalus.mizan.math.ir.context;

import ai.andalus.mizan.math.ir.proposition.Proposition;
import java.util.Objects;

/**
 * A proposition explicitly accepted as a premise in a context.
 * This does not mean the proposition has been proved.
 */
public record Assumption(Proposition proposition, AssumptionSource source) {

    public Assumption {
        Objects.requireNonNull(proposition, "proposition");
        Objects.requireNonNull(source, "source");
    }
}
