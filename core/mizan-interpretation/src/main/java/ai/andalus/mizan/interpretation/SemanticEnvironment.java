package ai.andalus.mizan.interpretation;

import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.context.MathematicalContext;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable declarations and explicit premises used during interpretation.
 * Assumptions support limited structural domain checks; they are not theorem-proved
 * or closed under arbitrary logical inference.
 */
public record SemanticEnvironment(
        MathematicalContext mathematicalContext,
        Map<SymbolId, PredicateDeclaration> predicates,
        AssumptionSet assumptions) {
    public SemanticEnvironment {
        Objects.requireNonNull(mathematicalContext, "mathematicalContext");
        Objects.requireNonNull(predicates, "predicates");
        Objects.requireNonNull(assumptions, "assumptions");
        var copy = new LinkedHashMap<SymbolId, PredicateDeclaration>();
        predicates.forEach((id, declaration) -> {
            Objects.requireNonNull(id, "predicate id");
            Objects.requireNonNull(declaration, "predicate declaration");
            if (!id.equals(declaration.id())) {
                throw new IllegalArgumentException("predicate map key must match declaration id");
            }
            copy.put(id, declaration);
        });
        predicates = Collections.unmodifiableMap(copy);
    }

    /** Backwards-compatible constructor with no assumptions. */
    public SemanticEnvironment(
            MathematicalContext mathematicalContext,
            Map<SymbolId, PredicateDeclaration> predicates) {
        this(mathematicalContext, predicates, AssumptionSet.empty());
    }

    public static SemanticEnvironment of(
            MathematicalContext context, Collection<PredicateDeclaration> declarations) {
        return of(context, declarations, AssumptionSet.empty());
    }

    public static SemanticEnvironment of(
            MathematicalContext context,
            Collection<PredicateDeclaration> declarations,
            AssumptionSet assumptions) {
        Objects.requireNonNull(declarations, "declarations");
        var indexed = new LinkedHashMap<SymbolId, PredicateDeclaration>();
        for (var declaration : declarations) {
            Objects.requireNonNull(declaration, "declaration");
            if (indexed.putIfAbsent(declaration.id(), declaration) != null) {
                throw new IllegalArgumentException(
                        "duplicate predicate id: " + declaration.id().value());
            }
        }
        return new SemanticEnvironment(context, indexed, assumptions);
    }

    public Optional<PredicateDeclaration> resolvePredicate(SymbolId id) {
        return Optional.ofNullable(predicates.get(Objects.requireNonNull(id, "id")));
    }
}
