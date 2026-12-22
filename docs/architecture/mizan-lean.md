# MizanLean Architecture

## Positioning

MizanLean is Mizan's Java integration with Lean 4. It is an integration layer, not a new theorem prover and not a reimplementation of Lean.

Lean 4 and optional Mathlib remain the actual formal environment. Lean's kernel is responsible for checking accepted proofs.

## Current module

The initial implementation is the optional Gradle module `:integrations:mizan-lean`. It depends on `:core:mizan-verification`; the reverse dependency is forbidden.

## Responsibilities

- Accept a caller-supplied formalization of one provider-neutral verification request.
- Invoke an explicitly configured Lean executable without a shell.
- Use a fresh temporary working directory and clean it after execution.
- Apply request-level or configured timeouts, terminate the process tree on timeout, and collect bounded diagnostics.
- Inspect the theorem's axiom dependencies and enforce a configurable trust allowlist.
- Preserve the exact checked Lean source, requested proposition/assumptions, provider identity, optional toolchain version, and provenance in the proof artifact.

## Formalization versus verification

The `LeanSourceFormalizer` boundary converts a `VerificationRequest` into a `LeanSource` containing a named theorem declaration and its proof term. The process provider checks that source; it does not discover a proof or translate arbitrary Math IR by itself.

A formalizer is a trusted component. The adapter binds the returned proof artifact to the original request, but it cannot independently establish that the Lean source faithfully encodes that request. A future built-in formalizer needs explicit, tested mappings for every supported Math IR construct and must reject unsupported or ambiguous constructs.

## Axiom trust policy

After Lean checks the source, the adapter appends `#print axioms` for the named theorem. A successful result is returned only when the axiom report is present and every reported axiom belongs to the configured allowlist. The default allowlist is Lean's standard logical basis: `propext`, `Classical.choice`, and `Quot.sound`. In particular, `sorryAx` is not allowed by default.

Applications may deliberately extend the allowlist for a controlled development, but doing so changes the trust assumptions and should be documented in the resulting verification policy. Axiom-report parsing is intentionally fail-closed: an unrecognized report yields `INCONCLUSIVE`, not `PROVED`.

## Process and security boundaries

The runner invokes the executable directly with an argument vector, not through a shell. It uses a fresh temporary directory, drains merged stdout/stderr continuously, retains at most one MiB of output, honors a timeout, terminates descendant processes, and attempts cleanup.

This is not an operating-system sandbox. Lean source and imported project code can execute elaborator commands or otherwise perform work during compilation. Do not run untrusted Lean projects without external isolation and authorization. The current runner uses the process environment as configured by the host and does not yet provide Lake project orchestration or resource quotas beyond timeout and output retention.

## Future work

- Built-in, versioned Math IR-to-Lean formalizers for explicitly supported subsets.
- Lake project/workspace support and explicit dependency configuration.
- Toolchain discovery and version probing.
- Stronger process resource limits and OS-level sandbox integration.
- Integration tests against pinned Lean 4 toolchains and Mathlib versions.
- Independent publication/extraction if MizanLean becomes a separately versioned Andalus project.
