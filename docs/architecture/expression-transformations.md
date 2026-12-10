# Expression Transformation Architecture

## Separate responsibilities

- **Visitor:** read-only traversal and inspection.
- **Transformer:** immutable structural transformation.
- **Rewrite rule:** one mathematical rewrite with explicit applicability and preconditions.
- **Pipeline:** bounded orchestration of transformations and trace collection.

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

The `:core:mizan-transformation` module provides the initial expression visitor,
immutable transformer, three-valued rewrite preconditions, deterministic
post-order pipeline, pass/step budgets, cancellation, cycle detection, traces,
and optional artifact-level provenance propagation. It intentionally ships no
built-in algebraic rewrite rules. See [Expression Transformation design](../design/expression-transformations.md)
for the executable contracts and current limits.
