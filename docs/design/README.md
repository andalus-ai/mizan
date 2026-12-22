# Design Documentation

Design documents describe mathematical and API contracts in greater detail than the architecture overview.

- [Math IR v1](math-ir-v1.md) — current expression and numeric model scope.
- [Numeric semantics](numeric-semantics.md) — exact versus approximate values and representation boundaries.
- [Symbols and contexts](symbols-and-contexts.md) — stable symbol declarations and immutable lexical scopes.
- [Propositions and assumptions](propositions-and-assumptions.md) — truth-bearing statements and explicit premise collections.
- [Source provenance](source-provenance.md) — source references and artifact-level lineage contracts.
- [Interpretation semantics](interpretation-semantics.md) — semantic analysis, scalar type inference, and diagnostics.
- [Expression and proposition transformation](expression-transformations.md) — immutable expression/proposition traversal, expression rewrite preconditions, bounded pipelines, traces, and artifact lineage.
- [Exact numeric constant folding](exact-numeric-constant-folding.md) — supported exact literal operations and deliberate exclusions.
- [Provider-neutral verification API](provider-neutral-verification.md) — provider SPI, request/result semantics, and proof-artifact trust boundaries.
- [MizanLean provider contract](mizanlean-provider.md) — formalizer boundary, process execution, and axiom trust policy.

These documents describe the initial implementation slice and its planned evolution. They are not a claim that every mathematical type or capability is already supported.
