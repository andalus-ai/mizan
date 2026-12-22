# Agent Instructions

## Project purpose

Mizan is a Java-first, modular ecosystem for mathematical representation, interpretation, reasoning, formalization, and verification. It connects mathematical inputs with numerical computing, symbolic engines, and formal theorem provers without making any one provider mandatory.

Related projects:
- **Aljabr** owns Java-first numerical, linear algebra, statistical, tensor, and scientific computation.
- **MizanLean** provides Java interoperability with Lean 4.
- **Lean 4 / Mathlib** provide the external theorem-proving environment and mathematical library.
- CAS and rendering engines are optional providers.

Mizan is not intended to reimplement every mathematical or computational capability.

## Architectural principles

1. Keep modules cohesive and responsibilities explicit.
2. Follow SOLID principles without gratuitous abstractions.
3. Maintain a single source of truth for public contracts.
4. Avoid god classes, god packages, and oversized source files.
5. Prefer composition and capability-oriented contracts.
6. Keep integrations optional and provider-neutral.
7. Avoid circular dependencies.
8. Prefer immutable mathematical representations.
9. Preserve mathematical meaning, assumptions, and provenance.
10. Optimize only when measurements justify it.

A one-stop mathematical ecosystem must not become a monolith.

## Module ownership

### Math IR

Owns mathematical expressions, numeric semantics, mathematical types, domains, symbols, assumptions, propositions, and engine-neutral serialization contracts.

Math IR must not depend on MizanLean, Aljabr, Lean internals, CAS implementations, LaTeX parser implementations, rendering frameworks, or AI providers.

### Interpretation

Owns parsing workflows, symbol resolution, semantic analysis, type checking, and domain/assumption analysis. It must distinguish syntactic validity from semantic validity.

### Transformation

Owns visitors, immutable transformers, rewrite rules, normalization pipelines, diagnostics, and transformation traces. It must not silently apply rules whose preconditions are not established. The generic transformation module must not depend on concrete algebraic rule packs.

Proposition traversal is separate from expression traversal. Proposition transformers recurse through logical operands and delegate embedded expression transformations through an explicit hook. Structural proposition transformation must not be described as truth evaluation, logical equivalence checking, theorem proving, or proof construction. Do not add a separate proposition rewrite pipeline until concrete rules and appropriate correctness/trace semantics justify it.

### Arithmetic transformation rules

The optional arithmetic rule module owns concrete exact numeric literal folds and depends on the generic transformation API. Keep it independently selectable. Do not move arithmetic policy into Math IR or the generic pipeline.

### Verification

The `:core:mizan-verification` module owns provider-neutral verification requests, result/status contracts, diagnostics, a provider SPI, and proof-artifact metadata. It depends on Math IR only. It does not generate Lean source, execute provers, provide a provider registry, or implement a trusted proof kernel.

A provider may report `PROVED` only after its trusted checking mechanism accepts the proof and the returned artifact is bound to the exact proposition and assumptions in the request. `NOT_PROVED` is not equivalent to false or refuted. Keep inconclusive, unsupported, failed, and cancelled outcomes distinct. Do not treat assumptions as proven theorems.

### MizanLean

Owns Java-to-Lean interoperability, toolchain discovery/configuration, process lifecycle, Lean source submission, diagnostics, and optional Lake integration. It must use the actual Lean environment for proof checking; it must not reimplement Lean's kernel or duplicate Mathlib.

The optional `:integrations:mizan-lean` module implements the provider-neutral verification SPI without leaking Lean-specific types into the core API. It accepts a caller-supplied `LeanSourceFormalizer`; do not imply that it can automatically prove arbitrary Math IR propositions. The formalizer is a trusted boundary and must reject unsupported or ambiguous constructs.

### Integrations

Aljabr, CAS, rendering, OCR, and other providers are optional integrations behind stable Java contracts. Do not make them mandatory dependencies of Math IR.

## Dependency rules

- Math IR is foundational.
- Interpretation and transformation consume Math IR.
- Arithmetic rule packs consume the generic transformation API.
- Verification consumes Math IR and verification contracts.
- MizanLean integrates with verification contracts and Lean-specific tooling.
- Aljabr and CAS adapters exchange Math IR through explicit contracts.
- Applications compose only the capabilities they need.

Forbidden dependencies include:
- Math IR -> MizanLean
- Math IR -> Aljabr
- Math IR -> CAS implementation
- Aljabr -> Mizan
- Core -> optional provider implementation

Do not introduce circular dependencies.

## Java and JDK policy

JDK 28 is the primary development target for this project. The minimum supported JDK and release compatibility policy must be explicitly documented before implementation artifacts are published.

Use modern Java features when they improve clarity, safety, or performance:
- Records for suitable immutable data carriers.
- Sealed interfaces for controlled expression families.
- Pattern matching for readable structural processing.
- Valhalla value objects when supported by the selected toolchain and justified by value semantics and measurements.
- Vector API for computational kernels, primarily in Aljabr rather than Math IR.
- FFM for justified native integrations.

Do not make public APIs unnecessarily dependent on preview features. Check the actual target JDK documentation and build before relying on feature status. Benchmark performance-sensitive changes.

## Mathematical correctness

Always distinguish:
- Exact values from approximate values.
- Mathematical real numbers from floating-point representations.
- Expression types from mathematical domains.
- Assumptions from proven propositions.
- Symbolic equivalence from numerical similarity.
- CAS output from formally verified results.
- Proof validity from correctness of the original input interpretation.

Never silently assume that a variable is real, a denominator is nonzero, a matrix is invertible, or a function is continuous/differentiable. Record required preconditions and assumptions explicitly.

## Expression transformation

Keep visitor, transformer, rewrite-rule, and pipeline responsibilities separate.

Transformations should preserve unchanged nodes where practical, retain artifact-level provenance, report diagnostics, respect preconditions, support bounded execution, and detect cycles or repeated states. Provide deterministic trace information. A rewrite rule may run only when its preconditions are explicitly satisfied; unknown preconditions must not authorize a rewrite. Keep visitors, structural transformers, rewrite rules, and pipeline orchestration as separate contracts. The initial expression pipeline is deterministic and post-order, with caller-configurable pass/step limits and cancellation.

Concrete rules must document their mathematical scope and use exact arithmetic only when the result representation preserves exactness. Approximate values must not enter exact folds. Unsupported exact results, such as non-terminating decimal quotients in a finite decimal representation, must remain unchanged rather than being rounded silently. Do not add symbolic identities or commutative/reassociation rules without explicit domain/type semantics and equivalence tests.

## Verification correctness

A verification result is meaningful only with its provider identity, exact goal, assumptions, and reproducibility context. Retain the proof artifact and toolchain metadata where available. The artifact payload is provider-defined and is not, by itself, a replacement for the provider's trusted checker. A successful proof validates the formal proposition under formal assumptions; it does not validate the correctness of upstream OCR, parsing, or AI interpretation. Do not describe `NOT_PROVED` as a counterexample or refutation.

The MizanLean adapter may return `PROVED` only after Lean exits successfully, the theorem's axiom report is parsed, and every reported axiom is allowlisted. Missing or unrecognized axiom reports must fail closed as `INCONCLUSIVE`. The default trust allowlist is `propext`, `Classical.choice`, and `Quot.sound`; do not silently add project axioms or `sorryAx`.

## API and implementation conventions

Public APIs should have clear contracts, meaningful domain types, predictable lifecycle and failure behavior, useful diagnostics, and no unnecessary provider leakage.

Avoid duplicate abstractions and speculative frameworks. Split API and implementation artifacts only when independent dependency selection, alternative implementations, compatibility, or lifecycle boundaries justify it.

## Serialization and compatibility

Math IR serialization must be versioned and engine-neutral. Do not use Java implementation class names as canonical node identifiers. Preserve exact numeric semantics, expression structure, types, domains, assumptions, definitions, and optional provenance. Handle unknown extensions explicitly.

## Testing

Meaningful features require tests appropriate to their behavior:
- Unit tests for value and expression semantics.
- Property-based tests for mathematical invariants.
- Golden tests for serialization.
- Integration tests for external providers.
- Architecture tests for dependency boundaries.
- Benchmarks for performance-sensitive changes.

Cover edge cases, assumptions, exact values, and invalid operations. Compilation alone is not sufficient validation. Never claim Lean verification unless the actual Lean environment checked the proof.

## MizanLean process safety

Treat Lean project execution as execution of external code. Use explicit timeouts, cancellation and cleanup, controlled working directories, configurable resource limits where available, clear diagnostics, safe temporary-file handling, and explicit toolchain selection. The current process runner is not an OS sandbox; Lean source, imports, macros, and elaborators can execute code. Do not execute untrusted downloaded projects without external isolation and authorization.

Invoke Lean without a shell, retain bounded process output, terminate descendant processes on timeout, and clean temporary workspaces. Keep the formalizer separate from the process runner. A formalizer must reject unsupported Math IR constructs rather than guess semantics.

## Documentation

Update relevant documentation when architecture or behavior changes. Keep README, architecture, design, development, integration, and decision documentation consistent with the implementation. Mark proposals and planned capabilities clearly; do not document unimplemented features as available.

Use Mermaid for source-controlled diagrams when they clarify relationships or workflows.

## Build and change management

Follow existing Gradle conventions. Avoid duplicated dependency versions, unnecessary plugins, hidden build-time downloads, and unnecessary native dependencies. Keep optional integrations independently selectable.

Before significant changes:
1. Inspect existing code and architecture.
2. Identify the owning module.
3. Check for existing reusable contracts.
4. Explain dependency and compatibility impacts.

Prefer small, cohesive changes. Update tests, docs, and relevant ADRs together. Report commands actually executed and their results; never claim unrun checks passed.

## Implementation philosophy

Prefer the smallest complete, reusable implementation. Do not over-generalize mathematical abstractions, duplicate existing capabilities, couple core APIs to external engines, or optimize without measurements. The goal is a trustworthy, extensible, Java-first mathematical ecosystem with excellent developer experience.
