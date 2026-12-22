# Mizan

**Mizan** is a Java-first mathematical interpretation, reasoning, formalization, and verification ecosystem.

Mizan connects mathematical representations and reasoning workflows with numerical computing, symbolic engines, and formal theorem provers. It is designed as a modular ecosystem: core mathematical representations remain independent of optional computation and verification providers.

## Project direction

- **Math IR** — an engine-neutral representation of mathematical expressions, types, domains, assumptions, propositions, and provenance.
- **Interpretation** — parsing, semantic analysis, symbol resolution, and mathematical formalization.
- **Transformation** — expression and proposition traversal, immutable structural transformation, and mathematically justified rewrite rules.
- **Verification API** — provider-neutral verification requests, outcomes, diagnostics, and proof-artifact metadata.
- **MizanLean** — optional Java integration with Lean 4 for process-based proof checking.
- **Integrations** — optional providers such as Aljabr, computer algebra systems, and mathematical renderers.

## Design principles

- Java-first, modular, and provider-neutral.
- Mathematical meaning, assumptions, and provenance are explicit.
- Exact values are distinguished from approximate numerical representations.
- Formal verification is delegated to the actual theorem prover.
- Optional integrations do not become mandatory dependencies of the core.
- Modern JDK capabilities are adopted when they provide measurable or meaningful benefits.

## Status

Mizan is in its initial implementation phase. Math IR establishes immutable expression nodes, exact/approximate numeric value models, mathematical types and domains, immutable symbol contexts, propositions, assumption sets, and artifact-level source provenance. Interpretation provides initial symbol resolution, scalar type inference, signature checks, and semantic diagnostics. Transformation provides reusable expression and proposition visitors/transformers, explicit expression rewrite preconditions, bounded deterministic expression pipelines, traces, and artifact-level lineage propagation. The optional arithmetic-rules module provides exact literal folding for integer, rational, and supported decimal operations; it deliberately excludes approximate arithmetic and unsupported exact results. The verification module defines provider-neutral requests, result statuses, diagnostics, a provider SPI, and proof-artifact metadata. The optional MizanLean integration adds a process-based Lean 4 provider with explicit source-formalizer injection, timeouts, temporary workspaces, diagnostics, and an axiom allowlist. No built-in Math IR-to-Lean formalizer or automatic theorem-discovery engine is included yet.

## Documentation

- [Architecture overview](docs/architecture/overview.md)
- [Module boundaries](docs/architecture/module-boundaries.md)
- [Dependency rules](docs/architecture/dependency-rules.md)
- [Expression and proposition transformation architecture](docs/architecture/expression-transformations.md)
- [Verification architecture](docs/architecture/verification.md)
- [Provider-neutral verification API](docs/design/provider-neutral-verification.md)
- [MizanLean architecture](docs/architecture/mizan-lean.md)
- [MizanLean provider contract](docs/design/mizanlean-provider.md)
- [Math IR v1](docs/design/math-ir-v1.md)
- [Numeric semantics](docs/design/numeric-semantics.md)
- [Exact numeric constant folding](docs/design/exact-numeric-constant-folding.md)
- [Source provenance](docs/design/source-provenance.md)
- [Interpretation semantics](docs/design/interpretation-semantics.md)
- [JDK policy](docs/development/jdk-policy.md)
- [Architecture decision records](docs/decisions/README.md)
- [Contributing](CONTRIBUTING.md)

## License

License selection and repository licensing metadata will be established before the first public implementation release.
