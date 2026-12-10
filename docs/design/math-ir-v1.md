# Math IR v1 — Initial Model

## Goals

The first Math IR implementation establishes a small immutable and engine-neutral foundation for mathematical expressions, types, numeric domains, and mathematical context.

It provides:
- A sealed expression root with numeric literals, symbol references, unary/binary operations, and function applications.
- Explicit numeric value variants for exact integers, exact rationals, exact decimals, and approximate binary floating-point values.
- Scalar, fixed-dimension vector, fixed-shape matrix, and function types.
- Common numeric domains with explicit inclusion and join operations.
- Stable symbol identities and immutable symbol declarations.
- Immutable mathematical contexts containing declarations and explicit assumptions.
- A small proposition model for binary mathematical relations.

## Types and domains

`MathType` describes the shape and kind of a mathematical value. The initial model includes scalar, vector, matrix, and function types. Vector and matrix dimensions are positive, fixed integers in this first version; symbolic dimensions and dependent types are intentionally deferred.

`NumericDomain` describes restrictions on scalar values independently of their representation type. The initial ordered domains are natural numbers, integers, rationals, reals, and complex numbers. Domain inclusion and joins represent mathematical set relationships, not numerical conversions or runtime casts.

A symbol declaration may carry a numeric domain in addition to its scalar type. The scalar type must be capable of representing the domain's carrier type. This is a representational compatibility check, not proof that a particular symbol satisfies additional constraints.

## Symbols and context

`SymbolId` is the stable semantic identity; `displayName` is presentation metadata and is not used as the identity key. A `SymbolDeclaration` associates an identifier with a type and an optional numeric domain.

`MathematicalContext` is immutable. Adding a declaration or assumption returns a new context, and duplicate symbol identifiers are rejected. Context lookup is performed by `SymbolId`, not by display name. Lexical scopes, shadowing, and name resolution policies belong to the interpretation layer and are not inferred by this initial context.

## Propositions and assumptions

A `Proposition` represents a mathematical statement. The initial implementation supports binary relations between expressions. Constructing a proposition does not establish that it is true.

An `Assumption` records a proposition accepted as a premise in a context and retains a coarse source classification (user, imported, or system). An assumption is not a proof result. Proven propositions and proof artifacts will have separate verification contracts; assumptions must never be presented as formally verified facts.

## Deliberate scope

This slice does not yet define quantified propositions, logical connectives, predicates, proof status, source-level provenance, symbolic dimensions, tensor types, or a serialization schema. Those require dedicated design and compatibility decisions.

The expression model is not a CAS and does not perform evaluation or simplification. Context construction does not perform type inference or prove that assumptions are consistent.

## Immutability

Expression and type nodes are records or enums with constructor validation. Function argument lists and context collections are defensively copied. Numeric values use immutable JDK numeric classes or primitive values.

## Operators

Operators are semantic identifiers rather than source-language tokens. LaTeX syntax, CAS syntax, and Lean syntax belong in adapters and must not become the canonical operator representation.

## Compatibility

Do not serialize Java class names as stable node identifiers. A versioned serialization format will be designed before persistence or cross-process exchange becomes a supported public capability.
