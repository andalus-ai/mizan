# Dependency Rules

## Intended direction

The foundational Math IR is independent. Interpretation, transformation, and verification consume its contracts. Provider integrations sit at the edges. Concrete transformation rule packs are optional dependents of the generic transformation API.

```mermaid
flowchart TD
    APP[Applications and CLI]
    IR[Math IR]
    INPUT[Syntax and input adapters]
    INTERP[Interpretation]
    TRANS[Transformation API]
    RULES[Optional arithmetic rules]
    VERIFY[Provider-neutral verification API]
    LEAN[MizanLean provider adapter]
    ALJABR[Aljabr adapter]
    CAS[CAS adapters]
    RENDER[Rendering adapters]

    APP --> IR
    INPUT --> IR
    INTERP --> IR
    TRANS --> IR
    RULES --> TRANS
    VERIFY --> IR
    LEAN --> VERIFY
    LEAN --> IR
    ALJABR --> IR
    CAS --> IR
    RENDER --> IR
```

The diagram is logical: exact Gradle edges must follow the public contracts and implementation needs. MizanLean's future provider adapter may depend on the verification API; the verification API must never depend on MizanLean.

## Forbidden dependencies

- Math IR -> MizanLean.
- Math IR -> Aljabr.
- Math IR -> a CAS implementation.
- Math IR -> LaTeX parser or renderer.
- Aljabr -> Mizan.
- Foundational modules -> optional provider implementations.
- Generic transformation API -> concrete arithmetic rule packs.
- Verification API -> MizanLean, Lean internals, or any specific prover implementation.

## Dependency review checklist

Before adding a dependency, answer:
1. Which module owns the capability?
2. Is the dependency needed by a public contract or only an implementation?
3. Can it be optional or runtime-scoped?
4. Is an existing Andalus ecosystem project already responsible for it?
5. Does it introduce native code, licensing, toolchain, or security constraints?

Use architecture tests when Gradle modules exist to enforce forbidden edges.
