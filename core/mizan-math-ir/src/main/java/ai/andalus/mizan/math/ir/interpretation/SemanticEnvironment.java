package ai.andalus.mizan.math.ir.interpretation;

import ai.andalus.mizan.math.ir.context.MathematicalContext;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable semantic declarations used during interpretation.
 * Mathematical values/functions live in MathematicalContext; predicates have
 * a separate signature because a proposition is not a MathType expression.
 */
public record SemanticEnvironment(
        MathematicalContext mathematicalContext,
        Map<SymbolId, PredicateDeclaration> predicates) {
    public SemanticEnvironment {
        Objects.requireNonNull(mathematicalContext, "mathematicalContext");
        Objects.requireNonNull(predicates, "predicates");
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

    public static SemanticEnvironment of(
            MathematicalContext context, Collection<PredicateDeclaration> declarations) {
        Objects.requireNonNull(declarations, "declarations");
        var indexed = new LinkedHashMap<SymbolId, PredicateDeclaration>();
        for (var declaration : declarations) {
            Objects.requireNonNull(declaration, "declaration");
            if (indexed.putIfAbsent(declaration.id(), declaration) != null) {
                throw new IllegalArgumentException(
                        "duplicate predicate id: " + declaration.id().value());
            }
        }
        return new SemanticEnvironment(context, indexed);
    }

    public Optional<PredicateDeclaration> resolvePredicate(SymbolId id) {
        return Optional.ofNullable(predicates.get(Objects.requireNonNull(id, "id")));
    }
}
