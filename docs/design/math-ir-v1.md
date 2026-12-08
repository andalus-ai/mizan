# Math IR v1 — Initial Model

## Goals

The first Math IR implementation establishes a small immutable and engine-neutral foundation for mathematical expressions, types, and numeric domains.

It provides:
- A sealed expression root.
- Numeric literals.
- Symbol references with stable semantic identifiers.
- Unary and binary operator applications.
- Function applications.
- Explicit numeric value variants for exact integers, exact rationals, exact decimals, and approximate binary floating-point values.
- Scalar, fixed-dimension vector, fixed-shape matrix, and function types.
- Common numeric domains with explicit inclusion and join operations.

## Types and domains

`MathType` describes the shape and kind of a mathematical value. The initial model includes scalar, vector, matrix, and function types. Vector and matrix dimensions are positive, fixed integers in this first version; symbolic dimensions and dependent types are intentionally deferred.

`NumericDomain` describes restrictions on scalar values independently of their representation type. The initial ordered domains are natural numbers, integers, rationals, reals, and complex numbers. Domain inclusion and joins represent mathematical set relationships, not numerical conversions or runtime casts.

The `scalarType()` mapping provides a carrier-type upper bound. For example, the integer scalar representation can carry natural-number values, but not every integer is a natural number. A future symbol declaration/context layer will preserve both the declared type and domain constraint.

## Deliberate scope

This first slice does not yet define assumptions, propositions, symbolic dimensions, tensor types, source provenance, or a serialization schema. Those require dedicated design and compatibility decisions and will be added incrementally.

The initial expression model is not a CAS and does not perform evaluation or simplification.

## Immutability

Expression and type nodes are records or enums with constructor validation. Function argument lists are defensively copied. Numeric values use immutable JDK numeric classes or primitive values.

Symbol identity is represented separately from a symbol's display name. Symbol declarations, scopes, and context resolution are subsequent capabilities.

## Operators

Operators are semantic identifiers rather than source-language tokens. LaTeX syntax, CAS syntax, and Lean syntax belong in adapters and must not become the canonical operator representation.

## Compatibility

Do not serialize Java class names as stable node identifiers. A versioned serialization format will be designed before persistence or cross-process exchange becomes a supported public capability.
