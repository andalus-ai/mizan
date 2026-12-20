# Provider-Neutral Verification API

## Purpose

The verification API defines the boundary between Mizan's mathematical model and external proof-checking engines. It lets applications submit the same proposition-and-assumptions request to different providers without importing Lean, MizanLean, CAS, or provider-specific classes into the core contract.

The initial implementation lives in `:core:mizan-verification` and depends only on Math IR.

## Contract

- `VerificationRequest` contains one goal proposition, an explicit immutable `AssumptionSet`, optional artifact provenance, and an optional positive timeout.
- Assumptions are premises supplied to a verification attempt. They are not certified by inclusion in the request.
- `VerificationProvider` exposes a stable provider ID and accepts one request.
- `VerificationResult` retains the exact request alongside the provider, outcome, diagnostics, elapsed time, and optional summary.
- `ProofArtifact` retains the exact proposition and assumptions together with provider payload, media type, provider ID, optional toolchain version, and optional provenance. A `PROVED` result validates that its artifact's proposition and assumption declarations match the retained request.

## Outcome semantics

| Status | Meaning |
| --- | --- |
| `PROVED` | The provider's trusted checking mechanism accepted a proof for the requested proposition under the supplied assumptions. A proof artifact is mandatory. |
| `NOT_PROVED` | The provider completed its attempt but did not establish the proposition. This is not a claim that the proposition is false. |
| `INCONCLUSIVE` | The provider could not reach a conclusive outcome. |
| `UNSUPPORTED` | The provider does not support the request or a required feature. |
| `FAILED` | The attempt failed because of a provider, toolchain, or execution error. |
| `CANCELLED` | The attempt was cancelled before a conclusive result. |

A counterexample/refutation is intentionally not represented by `NOT_PROVED`. It requires a distinct evidence contract and should be added only with explicit semantics.

## Trust and correctness boundaries

1. A provider may return `PROVED` only after its trusted proof-checking mechanism accepts the proof.
2. The result retains the original request, and the core checks structural equality between its proposition/assumptions and those retained by the proof artifact. The provider must additionally ensure that the payload it submits/checks is the payload represented by that artifact. The core does not invent a canonical proposition fingerprint; canonical serialization and fingerprinting require a separate design.
3. The artifact payload is provider-defined. For Lean, it may be the exact submitted Lean source plus toolchain metadata; it is not a replacement for Lean's kernel.
4. A successful proof establishes the formal proposition under the supplied formal assumptions. It does not establish that an upstream parser, OCR system, AI model, or human correctly interpreted the original input.
5. A provider's result is an auditable claim by that provider. Consumers remain responsible for deciding which providers and toolchains they trust.

## Deliberate non-goals for v1

- No Lean-specific syntax, executable discovery, process handling, or Lake integration.
- No built-in provider registry, selection policy, retries, or multi-provider consensus.
- No proposition-to-Lean formalization or Math IR serialization.
- No claim that CAS output or numerical agreement constitutes a proof.
- No counterexample model or refutation evidence contract.
- No kernel implementation.

MizanLean should implement this provider contract in a separate integration module. The core verification API must remain usable without MizanLean or Lean installed.
