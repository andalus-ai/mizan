package ai.andalus.mizan.math.ir.type;

import java.util.List;
import java.util.Objects;

/** A function type with an ordered list of input types and one output type. */
public record FunctionType(List<MathType> inputTypes, MathType outputType) implements MathType {

    public FunctionType {
        inputTypes = List.copyOf(Objects.requireNonNull(inputTypes, "inputTypes"));
        Objects.requireNonNull(outputType, "outputType");
    }
}
