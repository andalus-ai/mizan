package ai.andalus.mizan.math.ir.type;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class MathTypeTest {

    @Test
    void vectorAndMatrixRequirePositiveDimensions() {
        assertThrows(IllegalArgumentException.class,
                () -> new VectorType(0, ScalarType.REAL));
        assertThrows(IllegalArgumentException.class,
                () -> new MatrixType(2, 0, ScalarType.REAL));
    }

    @Test
    void functionTypeCopiesInputTypes() {
        var inputs = new java.util.ArrayList<MathType>();
        inputs.add(ScalarType.REAL);

        var type = new FunctionType(inputs, ScalarType.COMPLEX);
        inputs.clear();

        assertEquals(List.of(ScalarType.REAL), type.inputTypes());
    }

    @Test
    void functionTypeAllowsZeroArgumentFunctions() {
        assertTrue(new FunctionType(List.of(), ScalarType.INTEGER).inputTypes().isEmpty());
    }
}
