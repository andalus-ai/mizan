package ai.andalus.mizan.math.ir.context;

import ai.andalus.mizan.math.ir.expression.SymbolId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable declarations and explicit assumptions for a mathematical task.
 * Context updates return new instances and never mutate an existing context.
 */
public final class MathematicalContext {

    private static final MathematicalContext EMPTY =
            new MathematicalContext(Map.of(), List.of());

    private final Map<SymbolId, SymbolDeclaration> declarations;
    private final List<Assumption> assumptions;

    private MathematicalContext(
            Map<SymbolId, SymbolDeclaration> declarations,
            List<Assumption> assumptions) {
        this.declarations = Map.copyOf(declarations);
        this.assumptions = List.copyOf(assumptions);
    }

    public static MathematicalContext empty() {
        return EMPTY;
    }

    public Map<SymbolId, SymbolDeclaration> declarations() {
        return declarations;
    }

    public List<Assumption> assumptions() {
        return assumptions;
    }

    public Optional<SymbolDeclaration> resolve(SymbolId id) {
        return Optional.ofNullable(declarations.get(Objects.requireNonNull(id, "id")));
    }

    public MathematicalContext withDeclaration(SymbolDeclaration declaration) {
        Objects.requireNonNull(declaration, "declaration");
        if (declarations.containsKey(declaration.id())) {
            throw new IllegalArgumentException("symbol already declared: " + declaration.id().value());
        }
        Map<SymbolId, SymbolDeclaration> updated = new LinkedHashMap<>(declarations);
        updated.put(declaration.id(), declaration);
        return new MathematicalContext(updated, assumptions);
    }

    public MathematicalContext withAssumption(Assumption assumption) {
        Objects.requireNonNull(assumption, "assumption");
        List<Assumption> updated = new ArrayList<>(assumptions);
        updated.add(assumption);
        return new MathematicalContext(declarations, updated);
    }
}
