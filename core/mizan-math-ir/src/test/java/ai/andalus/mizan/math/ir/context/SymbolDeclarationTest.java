package ai.andalus.mizan.math.ir.context;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.domain.NumericDomain;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.type.ScalarType;
import org.junit.jupiter.api.Test;

class SymbolDeclarationTest {
    @Test
    void acceptsDomainRepresentableByDeclaredScalarType() {
        var declaration = new SymbolDeclaration(
                new SymbolId("n"), "n", ScalarType.REAL, NumericDomain.NATURAL);
        assertEquals(NumericDomain.NATURAL, declaration.numericDomain().orElseThrow());
    }

    @Test
    void rejectsDomainThatExceedsDeclaredScalarType() {
        assertThrows(IllegalArgumentException.class, () ->
                new SymbolDeclaration(new SymbolId("z"), "z",
                        ScalarType.INTEGER, NumericDomain.RATIONAL));
    }

    @Test
    void rejectsBlankDisplayName() {
        assertThrows(IllegalArgumentException.class, () ->
                new SymbolDeclaration(new SymbolId("x"), " ", ScalarType.REAL));
    }
}
