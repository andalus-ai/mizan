# MizanLean Architecture

## Positioning

MizanLean is Mizan's Java integration with Lean 4. It is an integration layer, not a new theorem prover and not a reimplementation of Lean.

Lean 4 and optional Mathlib remain the actual formal environment. Lean's kernel is responsible for checking accepted proofs.

## Responsibilities

- Discover and configure Lean toolchains.
- Manage Lean process and session lifecycles.
- Submit Lean source and collect diagnostics.
- Manage controlled working directories and temporary artifacts.
- Optionally manage Lean projects and Lake.
- Preserve Lean version, project configuration, source, and verification provenance.

## Initial interoperability strategy

Start with process-based integration and explicit, versioned Java contracts. Keep Lean-specific protocol details inside MizanLean. Evaluate direct native interoperability only if a stable supported interface and measurable benefit justify it.

## Optionality and independent use

MizanLean should be usable by Java applications without adopting all Mizan modules. Lake support should be optional for workflows that only need to check a Lean source file in an existing environment.

## Security and reproducibility

Treat project execution as external code execution. Apply timeouts, cancellation, cleanup, controlled working directories, and resource limits where available. Do not silently install toolchains or execute untrusted projects.

Record toolchain and dependency versions, generated source, assumptions, diagnostics, and result status. A successful Lean check validates the generated formal proposition, not necessarily the correctness of its interpretation from an external source.
