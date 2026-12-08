# Math IR v1 — Initial Model

## Goals

The first Math IR implementation establishes a small immutable and engine-neutral foundation for mathematical expressions.

It provides:
- A sealed expression root.
- Numeric literals.
- Symbol references with stable semantic identifiers.
- Unary and binary operator applications.
- Function applications.
- Explicit numeric value variants for exact integers, exact rationals, exact decimals, and approximate binary floating-point values.

## Deliberate scope

This first slice does not yet define the complete mathematical type system, domains, assumptions, propositions, matrices, vectors, tensors, source provenance, or serialization schema. Those require dedicated design and compatibility decisions and will be added incrementally.

The initial expression model is not a CAS and does not perform evaluation or simplification.

## Immutability

Expression nodes are records with constructor validation. Function argument lists are defensively copied. Numeric values use immutable JDK numeric classes or primitive values.

Symbol identity is represented separately from a symbol's display name. Symbol declarations, scopes, and context resolution are subsequent capabilities.

## Operators

Operators are semantic identifiers rather than source-language tokens. LaTeX syntax, CAS syntax, and Lean syntax belong in adapters and must not become the canonical operator representation.

## Compatibility

Do not serialize Java class names as stable node identifiers. A versioned serialization format will be designed before persistence or cross-process exchange becomes a supported public capability.
