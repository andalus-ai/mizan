package ai.andalus.mizan.math.ir.context;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.domain.NumericDomain;
import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.expression.SymbolId;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import ai.andalus.mizan.math.ir.proposition.RelationOperator;
import ai.andalus.mizan.math.ir.proposition.RelationProposition;
import ai.andalus.mizan.math.ir.type.ScalarType;
import java.math.BigInteger;
import org.junit.jupiter.api.Test;

class MathematicalContextTest {

    @Test
    void declarationIsResolvedByStableIdentity() {
        var id = new SymbolId("x");
        var declaration = new SymbolDeclaration(
                id, "x", ScalarType.INTEGER, NumericDomain.NATURAL);

        var context = MathematicalContext.empty().withDeclaration(declaration);

        assertEquals(declaration, context.resolve(id).orElseThrow());
        assertTrue(context.resolve(new SymbolId("y")).isEmpty());
    }

    @Test
    void updatesDoNotMutatePreviousContext() {
        var initial = MathematicalContext.empty();
        var updated = initial.withDeclaration(
                new SymbolDeclaration(new SymbolId("x"), "x", ScalarType.REAL));

        assertTrue(initial.declarations().isEmpty());
        assertEquals(1, updated.declarations().size());
    }

    @Test
    void duplicateSymbolIdentityIsRejected() {
        var declaration = new SymbolDeclaration(
                new SymbolId("x"), "x", ScalarType.REAL);
        var context = MathematicalContext.empty().withDeclaration(declaration);

        assertThrows(IllegalArgumentException.class,
                () -> context.withDeclaration(declaration));
    }

    @Test
    void numericDomainMustFitDeclaredScalarType() {
        assertThrows(IllegalArgumentException.class,
                () -> new SymbolDeclaration(
                        new SymbolId("z"), "z", ScalarType.INTEGER, NumericDomain.REAL));
    }

    @Test
    void assumptionsAreExplicitAndContextScoped() {
        var proposition = new RelationProposition(
                new NumericLiteral(new IntegerValue(BigInteger.ONE)),
                RelationOperator.LESS_THAN,
                new NumericLiteral(new IntegerValue(BigInteger.TWO)));
        var assumption = new Assumption(proposition, AssumptionSource.USER);

        var context = MathematicalContext.empty().withAssumption(assumption);

        assertTrue(MathematicalContext.empty().assumptions().isEmpty());
        assertEquals(assumption, context.assumptions().getFirst());
    }
}
