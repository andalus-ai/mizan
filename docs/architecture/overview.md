# Mizan Architecture Overview

## Purpose

Mizan is a Java-first platform for mathematical representation, interpretation, reasoning, formalization, and verification. It connects mathematical content to computational and formal engines through explicit, provider-neutral contracts.

The guiding distinction is:

- **Aljabr:** how to compute mathematical operations efficiently.
- **Mizan:** what mathematical content means, how to represent and reason about it, and how to coordinate verification.
- **MizanLean:** how Java applications interoperate with Lean 4.
- **Lean 4 / Mathlib:** the external formal proof environment and mathematical library.

## Logical capabilities

1. **Math IR:** shared mathematical representation, including expressions, numeric semantics, types, domains, assumptions, propositions, and provenance.
2. **Input and syntax adapters:** LaTeX and, later, other sources such as OCR, natural language, and voice.
3. **Interpretation:** symbol resolution, semantic analysis, type checking, and formalization.
4. **Transformation:** structural traversal, normalization, and justified rewrite rules.
5. **Verification:** provider-neutral requests, outcomes, diagnostics, and proof-artifact metadata in `:core:mizan-verification`.
6. **MizanLean:** Lean toolchain/process interoperability and optional Lake project support; a future MizanLean adapter can implement the verification SPI.
7. **Optional integrations:** Aljabr, CAS, rendering, and other providers.

## Typical workflow

A source expression is parsed into syntax, interpreted as Math IR, checked against its types/domains/assumptions, and then sent to one or more consumers. A computation provider may evaluate it; a formalization provider may generate Lean source; MizanLean submits that source to the actual Lean environment for checking through the provider-neutral verification contract.

The source input, interpreted representation, generated source, assumptions, toolchain versions, and verification result should remain traceable.

## Trust boundaries

- Parsed syntax is not automatically semantically correct.
- AI-generated interpretation and formalization are untrusted until validated.
- CAS output is not automatically a formal proof.
- A successful Lean check establishes the generated proposition under its formal assumptions; it does not establish that the proposition faithfully captures the user's original intent.
- `NOT_PROVED` means only that a provider did not establish the goal; it is not a counterexample or proof of falsity.
- Floating-point numerical agreement is not a proof of symbolic equivalence.

## Design constraints

- Math IR must not depend on Aljabr, Lean, CAS, LaTeX parser implementations, or rendering frameworks.
- Aljabr must not depend on Mizan.
- Integrations remain optional.
- Mathematical assumptions and preconditions are explicit.
- The core is not a monolithic computer algebra system or theorem prover.
