package ai.andalus.mizan.math.ir.type;

/**
 * A mathematical type in the engine-neutral Math IR.
 *
 * <p>Types describe the shape and kind of values; numeric domains describe
 * mathematical restrictions on scalar values. The two concepts are kept
 * separate deliberately.</p>
 */
public sealed interface MathType
        permits ScalarType, VectorType, MatrixType, FunctionType {
}
