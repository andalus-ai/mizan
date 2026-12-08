# ADR-0001: Math IR Ownership and Independence

- **Status:** Accepted
- **Date:** 2026-12-08

## Context

Mizan needs a common mathematical representation that can be consumed by LaTeX and other input adapters, transformation and interpretation capabilities, Aljabr, CAS providers, renderers, and MizanLean.

If the representation depends on any one engine, it becomes difficult to reuse and risks coupling the entire ecosystem to provider-specific syntax or runtime types.

## Decision

Math IR is owned by Mizan and remains engine-neutral.

It represents mathematical meaning, including expression structure, exact/approximate numeric semantics, types, domains, symbols, assumptions, propositions, and optional provenance.

Math IR does not depend on Aljabr, Lean internals, MizanLean, CAS implementations, LaTeX parser implementations, rendering frameworks, or AI providers.

Providers adapt to Math IR through explicit contracts. Aljabr remains independent of Mizan.

## Alternatives considered

1. Use Lean expressions as the canonical representation.
2. Use a CAS-specific expression tree as the canonical representation.
3. Put mathematical representation inside Aljabr.
4. Define a provider-neutral Math IR owned by Mizan.

Options 1–3 couple the shared representation to a specific engine or project responsibility. Option 4 provides the required separation.

## Consequences

- Mizan can support multiple input and computation providers.
- Formalization and CAS translation require explicit adapters.
- The IR must model assumptions and numeric semantics carefully.
- Serialization needs a versioned, engine-neutral schema.
- Aljabr can consume Mizan representations without depending on Mizan itself.
