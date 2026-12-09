package ai.andalus.mizan.math.ir.context;

import ai.andalus.mizan.math.ir.expression.SymbolId;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable lexical scope for mathematical symbol declarations.
 *
 * <p>Declarations in the current scope shadow declarations with the same
 * identifier in parent scopes. Duplicate identifiers within one scope are
 * rejected. Display names are descriptive and are not used as identity.</p>
 */
public final class MathematicalContext {
    private final Optional<MathematicalContext> parent;
    private final Map<SymbolId, SymbolDeclaration> declarations;

    private MathematicalContext(Optional<MathematicalContext> parent,
                                Collection<SymbolDeclaration> declarations) {
        this.parent = Objects.requireNonNull(parent, "parent");
        Objects.requireNonNull(declarations, "declarations");

        var indexed = new LinkedHashMap<SymbolId, SymbolDeclaration>();
        for (var declaration : declarations) {
            Objects.requireNonNull(declaration, "declaration");
            if (indexed.putIfAbsent(declaration.id(), declaration) != null) {
                throw new IllegalArgumentException(
                        "duplicate symbol id in scope: " + declaration.id().value());
            }
        }
        this.declarations = Collections.unmodifiableMap(indexed);
    }

    /** Creates an empty root context. */
    public static MathematicalContext empty() {
        return new MathematicalContext(Optional.empty(), java.util.List.of());
    }

    /** Creates a child scope with the supplied local declarations. */
    public static MathematicalContext childOf(
            MathematicalContext parent, Collection<SymbolDeclaration> declarations) {
        return new MathematicalContext(Optional.of(Objects.requireNonNull(parent, "parent")),
                declarations);
    }

    /** Creates a root context with the supplied declarations. */
    public static MathematicalContext of(Collection<SymbolDeclaration> declarations) {
        return new MathematicalContext(Optional.empty(), declarations);
    }

    /** Returns declarations defined directly in this scope, in insertion order. */
    public Map<SymbolId, SymbolDeclaration> declarations() {
        return declarations;
    }

    /** Returns the parent scope, if this is not a root context. */
    public Optional<MathematicalContext> parent() {
        return parent;
    }

    /** Resolves an identifier in this scope and then its parent scopes. */
    public Optional<SymbolDeclaration> resolve(SymbolId id) {
        Objects.requireNonNull(id, "id");
        var local = declarations.get(id);
        if (local != null) {
            return Optional.of(local);
        }
        return parent.flatMap(scope -> scope.resolve(id));
    }

    /** Returns whether this scope or any parent scope declares the identifier. */
    public boolean contains(SymbolId id) {
        return resolve(id).isPresent();
    }
}
