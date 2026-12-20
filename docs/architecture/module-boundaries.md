# Module Boundaries

This document defines logical ownership. It is not a mandate to create a separate Gradle project for every package or capability.

## Core

### Math IR

Owns:
- Mathematical expression and proposition models.
- Exact and approximate numeric semantics.
- Mathematical type and domain descriptors.
- Symbols, definitions, assumptions, and contexts.
- Source provenance contracts.
- Engine-neutral serialization contracts.

Must remain independent of integrations and parser implementations.

### Math API and core services

Provide cohesive public entry points and shared orchestration only where multiple capabilities need them. Avoid turning core into a service locator or a god module.

## Interpretation

The `:core:mizan-interpretation` Gradle module depends on Math IR and owns syntax-to-semantics workflows, symbol resolution, semantic analysis, type checking, and domain/assumption analysis. Input-specific parsers remain adapters and are not dependencies of this module.

## Transformation

The `:core:mizan-transformation` Gradle module depends only on Math IR. It owns read-only expression visitors, immutable structural transformers, rewrite-rule contracts, bounded rewrite pipelines, transformation traces, diagnostics, and artifact-level provenance propagation. It must not depend on Interpretation or optional providers.

The optional `:core:mizan-transform-arithmetic` module depends on the generic transformation module and contributes concrete exact-arithmetic rewrite rules. This keeps policy-bearing algebraic rules out of the generic pipeline and lets consumers omit them when they do not need them.

## Verification

The `:core:mizan-verification` Gradle module depends only on Math IR. It owns:
- Provider-neutral verification requests with explicit assumptions and optional timeout/provenance.
- Provider SPI and stable provider identity.
- Distinct verification outcomes and provider-neutral diagnostics.
- Proof-artifact metadata and retained proposition/assumption binding.

It intentionally does not include a provider registry, scheduling/orchestration, Lean formalization, process execution, or a trusted proof kernel. Those responsibilities belong in application composition and provider integrations such as MizanLean.

## MizanLean

Owns Java interoperability with Lean 4:
- Lean executable/toolchain discovery and configuration.
- Process/session lifecycle and communication.
- Lean source submission and diagnostics.
- Optional Lake project and dependency management.
- Lean-specific artifact metadata.

The process integration should be the initial implementation path. A direct native/FFM path is a future option only if justified by a stable interface and measured benefit.

MizanLean should be usable independently where practical and must not require the full Mizan interpretation stack.

## Optional integrations

- **Aljabr:** numerical, linear algebra, tensor, statistical, and scientific execution.
- **CAS:** symbolic computation providers.
- **Rendering:** mathematical presentation engines.
- **Input providers:** OCR, handwriting, voice, and language-model adapters.

These integrations implement explicit contracts and must not leak provider-specific types into foundational Math IR APIs.

## Module creation policy

Create a separate Gradle artifact when at least one meaningful reason exists:
- Independent dependency selection or optionality.
- A stable public API with alternative implementations.
- A distinct lifecycle or runtime boundary.
- Independent release or compatibility needs.

Otherwise, keep the capability as a package within a cohesive module.
