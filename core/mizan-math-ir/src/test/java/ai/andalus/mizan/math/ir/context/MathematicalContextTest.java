package ai.andalus.mizan.math.ir.context;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.type.ScalarType;
import java.util.List;
import org.junit.jupiter.api.Test;

class MathematicalContextTest {
    @Test
    void resolvesLocalAndParentDeclarations() {
        var x = new SymbolDeclaration(new SymbolId("x"), "x", ScalarType.REAL);
        var y = new SymbolDeclaration(new SymbolId("y"), "y", ScalarType.INTEGER);
        var root = MathematicalContext.of(List.of(x));
        var child = MathematicalContext.childOf(root, List.of(y));

        assertEquals(x, child.resolve(x.id()).orElseThrow());
        assertEquals(y, child.resolve(y.id()).orElseThrow());
        assertFalse(child.contains(new SymbolId("missing")));
    }

    @Test
    void localDeclarationShadowsParentWithSameIdentity() {
        var outer = new SymbolDeclaration(new SymbolId("x"), "outer x", ScalarType.REAL);
        var inner = new SymbolDeclaration(new SymbolId("x"), "inner x", ScalarType.INTEGER);
        var context = MathematicalContext.childOf(
                MathematicalContext.of(List.of(outer)), List.of(inner));

        assertEquals(inner, context.resolve(inner.id()).orElseThrow());
    }

    @Test
    void rejectsDuplicateIdentifiersWithinOneScope() {
        var first = new SymbolDeclaration(new SymbolId("x"), "x", ScalarType.REAL);
        var second = new SymbolDeclaration(new SymbolId("x"), "another x", ScalarType.INTEGER);
        assertThrows(IllegalArgumentException.class,
                () -> MathematicalContext.of(List.of(first, second)));
    }

    @Test
    void declarationsAreImmutable() {
        var declarations = new java.util.ArrayList<SymbolDeclaration>();
        declarations.add(new SymbolDeclaration(
                new SymbolId("x"), "x", ScalarType.REAL));
        var context = MathematicalContext.of(declarations);
        declarations.clear();

        assertEquals(1, context.declarations().size());
        assertThrows(UnsupportedOperationException.class,
                () -> context.declarations().clear());
    }
}
