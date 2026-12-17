# Exact numeric constant folding

The optional arithmetic-rules module contributes a deliberately narrow rule to the generic transformation pipeline.

## Supported behavior

- Integer and rational literals support exact addition, subtraction, multiplication, and division.
- Integer-only addition, subtraction, and multiplication retain integer representation. Division produces a reduced rational.
- Decimal and integer literals can be combined using exact BigDecimal arithmetic; results retain decimal representation.
- Decimal division is folded only when the exact result has a terminating decimal expansion.
- Rational/decimal mixing, power, approximate values, and division by zero are not folded.

## Correctness boundaries

This rule folds literal operations only. It does not rewrite symbolic identities, reorder operands, reassociate expressions, or infer domains from assumptions. It does not treat binary floating-point arithmetic as exact arithmetic.

An unsupported operation returns NOT_SATISFIED, so the generic pipeline leaves the expression unchanged. This is not a claim that the operation is invalid; it means this rule does not have a supported exact result representation for it.

The rule does not perform semantic analysis. Callers should run the interpretation/domain-analysis stage when they need diagnostics such as division-by-zero errors.

## Example

The expression (6 / 8) + (1 / 3) can be folded in stages to exact rational literals. A decimal quotient such as 1 / 3 is left unchanged in the decimal domain because its decimal expansion does not terminate.
