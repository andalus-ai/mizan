# Numeric Semantics

## Exact and approximate values

Math IR distinguishes mathematical value semantics from the representation used by a numerical backend.

Initial variants:

| Model | Meaning | Representation |
|---|---|---|
| IntegerValue | Exact integer | BigInteger |
| RationalValue | Exact rational | Reduced numerator and positive denominator |
| DecimalValue | Exact base-10 decimal | BigDecimal |
| ApproximateValue | Finite binary floating-point approximation | double |

A Java double is not a mathematical real number. ApproximateValue makes that distinction explicit.

## Rational canonicalization

RationalValue:
- Rejects a zero denominator.
- Keeps the denominator positive.
- Reduces numerator and denominator by their greatest common divisor.
- Represents zero canonically as 0/1.

## Decimal semantics

DecimalValue preserves the supplied BigDecimal representation, including its scale. It is not automatically converted to a binary floating-point approximation.

## Backend boundary

Aljabr or another computation provider may choose a numerical representation appropriate to an operation. That choice must not mutate or redefine the source Math IR value.

Conversion from exact to approximate values should be explicit at the computation boundary, with precision and rounding policy documented by the provider.
