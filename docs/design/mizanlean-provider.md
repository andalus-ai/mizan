# MizanLean Provider Contract

## Module and dependency

The implementation lives in the optional `:integrations:mizan-lean` Gradle module. It depends on `:core:mizan-verification`; the core verification API does not depend on MizanLean, Lean, or Lean-specific libraries.

## Request flow

1. An application submits a provider-neutral `VerificationRequest`.
2. An injected `LeanSourceFormalizer` produces a `LeanSource` with a named theorem and proof term.
3. `LeanVerificationProvider` appends an axiom-inspection command and invokes the configured Lean executable directly, without a shell.
4. The process runner uses a temporary workspace, applies the effective timeout, drains output with a one-MiB retention cap, terminates descendants on timeout, and attempts workspace cleanup.
5. A successful exit is not sufficient by itself. The provider brackets the appended `#print axioms` output with per-run random markers, parses only that bounded region, requires a parseable axiom report, and rejects dependencies outside the configured allowlist. This prevents ordinary source output emitted before the inspection command from spoofing the report.
6. Only then does the provider return `PROVED` with a `ProofArtifact` bound to the exact proposition and assumptions from the request.

## Public types

- `LeanToolchain`: executable path, default timeout, optional caller-supplied version, and allowed axiom names.
- `LeanSource`: complete Lean source plus the qualified theorem identifier to inspect.
- `LeanSourceFormalizer`: injected mapping from provider-neutral requests to Lean source.
- `LeanVerificationProvider`: implementation of the core `VerificationProvider` SPI.

There is intentionally no built-in Math IR formalizer in this slice. The formalizer must reject unsupported constructs instead of emitting guessed Lean semantics. It is a trusted component: this adapter checks the source it receives but cannot prove that the source faithfully represents the Math IR request.

## Result mapping

| Lean execution outcome | Verification status |
| --- | --- |
| Exit code zero, axiom report parsed, all axioms allowlisted | `PROVED` |
| Lean reports a source/elaboration/type/proof error | `NOT_PROVED` |
| Axiom report missing or not recognized | `INCONCLUSIVE` |
| Axiom outside the configured trust allowlist | `NOT_PROVED` |
| Request cannot be formalized by the injected component | `UNSUPPORTED` |
| Executable launch or formalizer failure | `FAILED` |
| Thread interruption | `CANCELLED` |
| Execution timeout | `INCONCLUSIVE` |

A nonzero Lean exit is not a mathematical refutation. It means only that the supplied source did not pass checking.

## Axiom policy

The default allowlist contains `propext`, `Classical.choice`, and `Quot.sound`. This permits the standard Lean logical basis while rejecting `sorryAx` and arbitrary project axioms by default. Applications may extend the allowlist deliberately; doing so changes the trusted assumptions and should be recorded as policy.

The adapter fails closed when it cannot parse `#print axioms` output. This output format must be covered by integration tests for every supported Lean toolchain version before production use.

## Security limitations

The process runner avoids shell interpretation, uses a fresh temporary directory, bounds retained output, applies a timeout, and terminates descendant processes. These measures do not constitute an OS sandbox or hard memory/CPU quota.

Lean source, imported modules, macros, and elaborator extensions may execute code during compilation. Only run trusted Lean projects unless the process is additionally isolated by an OS/container sandbox. The initial runner inherits the host process environment and does not yet orchestrate Lake projects.

## Deferred work

- Versioned Math IR-to-Lean formalizers for explicitly supported proposition/expression subsets.
- Formalizer conformance tests that compare source statements with canonical Math IR encodings.
- Lean version probing and pinned toolchain integration tests.
- Lake workspace/dependency support.
- Stronger resource isolation and output/diagnostic structure.
- Artifact hashing and canonical proposition fingerprints.
