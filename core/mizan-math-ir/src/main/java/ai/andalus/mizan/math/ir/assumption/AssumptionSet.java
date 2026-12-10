package ai.andalus.mizan.math.ir.assumption;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Immutable, insertion-ordered set of named assumptions. */
public final class AssumptionSet {
    private final Map<AssumptionId, Assumption> assumptions;

    private AssumptionSet(Collection<Assumption> assumptions) {
        Objects.requireNonNull(assumptions, "assumptions");
        var indexed = new LinkedHashMap<AssumptionId, Assumption>();
        for (var assumption : assumptions) {
            Objects.requireNonNull(assumption, "assumption");
            if (indexed.putIfAbsent(assumption.id(), assumption) != null) {
                throw new IllegalArgumentException(
                        "duplicate assumption id: " + assumption.id().value());
            }
        }
        this.assumptions = Collections.unmodifiableMap(indexed);
    }

    public static AssumptionSet empty() {
        return new AssumptionSet(java.util.List.of());
    }

    public static AssumptionSet of(Collection<Assumption> assumptions) {
        return new AssumptionSet(assumptions);
    }

    public Map<AssumptionId, Assumption> assumptions() {
        return assumptions;
    }

    public Optional<Assumption> find(AssumptionId id) {
        return Optional.ofNullable(assumptions.get(Objects.requireNonNull(id, "id")));
    }

    public boolean isEmpty() {
        return assumptions.isEmpty();
    }

    public int size() {
        return assumptions.size();
    }
}
