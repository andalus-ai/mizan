package ai.andalus.mizan.math.ir.assumption;

import static org.junit.jupiter.api.Assertions.*;

import ai.andalus.mizan.math.ir.proposition.TruthProposition;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class AssumptionSetTest {
    @Test
    void storesAssumptionsByStableIdentity() {
        var assumption = new Assumption(new AssumptionId("premise-1"), TruthProposition.TRUE);
        var set = AssumptionSet.of(List.of(assumption));

        assertEquals(assumption, set.find(assumption.id()).orElseThrow());
        assertEquals(1, set.size());
    }

    @Test
    void rejectsDuplicateIds() {
        var first = new Assumption(new AssumptionId("a"), TruthProposition.TRUE);
        var second = new Assumption(new AssumptionId("a"), TruthProposition.FALSE);
        assertThrows(IllegalArgumentException.class,
                () -> AssumptionSet.of(List.of(first, second)));
    }

    @Test
    void isDefensiveAndImmutable() {
        var values = new ArrayList<Assumption>();
        values.add(new Assumption(new AssumptionId("a"), TruthProposition.TRUE));
        var set = AssumptionSet.of(values);
        values.clear();

        assertEquals(1, set.size());
        assertThrows(UnsupportedOperationException.class,
                () -> set.assumptions().clear());
    }
}
