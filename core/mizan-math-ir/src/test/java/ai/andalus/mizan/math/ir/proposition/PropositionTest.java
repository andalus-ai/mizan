package ai.andalus.mizan.math.ir.proposition;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.expression.NumericLiteral;
import ai.andalus.mizan.math.ir.numeric.IntegerValue;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PropositionTest {
    private static NumericLiteral integer(long value) {
        return new NumericLiteral(new IntegerValue(BigInteger.valueOf(value)));
    }

    @Test
    void comparisonRetainsExpressionStructure() {
        var proposition = new ComparisonProposition(
                integer(2), ComparisonOperator.LESS_THAN, integer(3));
        assertEquals(ComparisonOperator.LESS_THAN, proposition.operator());
        assertEquals(integer(2), proposition.left());
    }

    @Test
    void logicalOperatorsEnforceArity() {
        var truth = TruthProposition.TRUE;
        assertDoesNotThrow(() -> LogicalProposition.not(truth));
        assertDoesNotThrow(() -> LogicalProposition.and(truth, truth));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalProposition(LogicalOperator.NOT, List.of(truth, truth)));
        assertThrows(IllegalArgumentException.class,
                () -> new LogicalProposition(LogicalOperator.IMPLIES, List.of(truth)));
    }

    @Test
    void predicateArgumentsAreDefensivelyCopied() {
        var args = new ArrayList<ai.andalus.mizan.math.ir.expression.MathExpression>();
        args.add(integer(1));
        var proposition = new PredicateProposition(
                new ai.andalus.mizan.math.ir.expression.SymbolId("positive"), args);
        args.clear();
        assertEquals(1, proposition.arguments().size());
    }
}
