# Verification Architecture

Mizan's verification layer defines a provider-neutral request/result boundary over Math IR. The API lives in `:core:mizan-verification`; concrete integrations implement its `VerificationProvider` SPI.

```mermaid
flowchart TD
    A[Math IR proposition + assumptions]
    B[VerificationRequest]
    C[VerificationProvider SPI]
    D[LeanSourceFormalizer]
    E[Lean 4 process and kernel]
    F[VerificationResult + ProofArtifact]

    A --> B --> C
    C --> D
    D --> E
    E --> F
```

The core contract does not generate Lean source or execute a prover. The optional `:integrations:mizan-lean` module accepts an injected `LeanSourceFormalizer`, invokes an explicitly configured Lean executable, and inspects the theorem's axiom dependencies before returning `PROVED`.

Formalization and verification are distinct trust boundaries. The adapter can establish that Lean accepted the supplied source and that its reported axioms satisfy the configured allowlist. It cannot independently establish that a formalizer encoded the original Math IR proposition faithfully. A future built-in formalizer must have explicit mappings and reject unsupported constructs.

A `PROVED` result requires a proof artifact bound to the original request. `NOT_PROVED` is deliberately not synonymous with false or refuted. Timeouts and missing axiom reports are inconclusive; unsupported formalization, execution failures, and cancellation remain distinct outcomes.

See [provider-neutral verification API](../design/provider-neutral-verification.md) and [MizanLean provider contract](../design/mizanlean-provider.md) for the detailed trust semantics.
