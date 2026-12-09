package ai.andalus.mizan.math.ir.interpretation;

/** Stable machine-readable categories for semantic-analysis diagnostics. */
public enum DiagnosticCode {
    UNDECLARED_SYMBOL,
    UNDECLARED_FUNCTION,
    UNDECLARED_PREDICATE,
    SYMBOL_IS_NOT_FUNCTION,
    FUNCTION_ARITY_MISMATCH,
    FUNCTION_ARGUMENT_TYPE_MISMATCH,
    UNSUPPORTED_EXPRESSION_TYPE,
    OPERATOR_REQUIRES_SCALAR,
    INCOMPATIBLE_OPERANDS,
    ORDERING_REQUIRES_REAL_SCALAR,
    INVALID_PROPOSITION
}
