# Verification Architecture

Mizan's verification layer defines a provider-neutral request/result boundary over Math IR. The initial Java API is in `:core:mizan-verification`.

```mermaid
flowchart TD
    A[Math IR proposition + assumptions] --> B[VerificationRequest]
    B --> C[VerificationProvider SPI]
    C --> D[External trusted prover]
    D --> E[VerificationResult]
    E --> F[ProofArtifact + diagnostics]
    C -. implemented by .-> G[MizanLean adapter]
    G --> D
```

The core contract does not generate Lean source or execute a prover. MizanLean owns Lean-specific formalization, toolchain discovery, process lifecycle, and diagnostics. The provider must bind any successful proof artifact to the exact proposition and assumptions it checked.

A `PROVED` result requires a proof artifact. `NOT_PROVED` is deliberately not synonymous with false or refuted; it means only that the provider did not establish the goal. Provider failures, unsupported requests, inconclusive attempts, and cancellation remain distinct statuses.

See [provider-neutral verification API](../design/provider-neutral-verification.md) for the contract and trust semantics.
