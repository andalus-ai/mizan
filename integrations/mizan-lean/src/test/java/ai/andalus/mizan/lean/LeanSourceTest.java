package ai.andalus.mizan.lean;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class LeanSourceTest {

    @Test
    void acceptsQualifiedLeanIdentifiers() {
        assertDoesNotThrow(() -> new LeanSource(
                "Mizan.Generated.goal_1",
                "theorem Mizan.Generated.goal_1 : True := by trivial"));
    }

    @Test
    void rejectsInvalidTheoremName() {
        assertThrows(IllegalArgumentException.class,
                () -> new LeanSource("goal; #eval 1", "theorem goal : True := by trivial"));
    }

    @Test
    void rejectsBlankSource() {
        assertThrows(IllegalArgumentException.class,
                () -> new LeanSource("goal", "  "));
    }
}
