# Design Documentation

Design documents describe mathematical and API contracts in greater detail than the architecture overview.

- [Math IR v1](math-ir-v1.md) — expression, numeric, type, domain, symbol, and context model.
- [Numeric semantics](numeric-semantics.md) — exact versus approximate values and representation boundaries.
- [Symbols and contexts](symbols-and-contexts.md) — stable symbol declarations and immutable lexical scopes.
- [Propositions and assumptions](propositions-and-assumptions.md) — truth-bearing statements and explicit premise collections.
- [Source provenance](source-provenance.md) — source references and artifact-level lineage contracts.
- [Interpretation semantics](interpretation-semantics.md) — semantic analysis, scalar type inference, and diagnostics.
- [Expression transformation](expression-transformations.md) — immutable traversal, rewrite preconditions, bounded pipelines, traces, and artifact lineage.

These documents describe the current implementation slice and its planned evolution. They are not a claim that every mathematical type or capability is already supported.
