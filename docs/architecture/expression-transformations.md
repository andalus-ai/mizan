# Expression Transformation Architecture

## Separate responsibilities

- **Visitor:** read-only traversal and inspection.
- **Transformer:** immutable structural transformation.
- **Rewrite rule:** one mathematical rewrite with explicit applicability and preconditions.
- **Pipeline:** bounded orchestration of transformations and trace collection.
- **Rule pack:** optional collection of concrete rules, layered on top of the generic transformation API.

Do not combine parsing, type checking, simplification, formalization, and numerical evaluation in one processor.

## Correctness requirements

A rewrite must identify the assumptions and domain conditions under which it is valid. For example, simplifying sqrt(x^2) to x is not generally valid over the reals; without a non-negativity assumption the result is |x|.

Distinguish:
- **Established equivalent:** justified under the current context.
- **Conditional:** valid only if additional conditions hold.
- **Unverified proposal:** suggested by a provider but not established by Mizan.

A CAS suggestion must not be silently promoted to a formally verified result.

## Pipeline requirements

A transformation pipeline should support:
- Deterministic rule ordering.
- Explicit transformation policy.
- Execution budget and cancellation.
- Cycle or repeated-state detection.
- Diagnostics and optional trace.
- Provenance preservation.
- No-op reuse of unchanged immutable nodes where practical.

The initial implementation should favor simple, explicit contracts over a generalized rewrite framework.

## Initial implementation

The `:core:mizan-transformation` module provides the generic expression visitor, immutable transformer, three-valued rewrite preconditions, deterministic post-order pipeline, pass/step budgets, cancellation, cycle detection, traces, and optional artifact-level provenance propagation.

The optional `:core:mizan-transform-arithmetic` module currently provides exact literal folding for integer/rational arithmetic and supported decimal operations. It deliberately excludes approximate arithmetic, symbolic identities, rational/decimal mixing, non-terminating decimal quotients, and power. Unsupported cases remain unchanged. See [Exact numeric constant folding](../design/exact-numeric-constant-folding.md) for the precise contract.

## Future rule design

Add symbolic identities only after Math IR and semantic analysis can establish the necessary scalar type, domain, and operator semantics. In particular, do not assume that an arbitrary binary operation is commutative or that floating-point reassociation preserves results.
