# Interpretation: Semantic Analysis

## Responsibility

The `mizan-interpretation` module consumes Math IR and checks whether its
semantic nodes are meaningful under a supplied declaration environment. It does
not parse LaTeX or natural language, rewrite expressions, evaluate formulas, or
prove propositions.

The module depends on `mizan-math-ir`; Math IR does not depend on
Interpretation. Syntax-specific front ends translate source syntax into Math IR
and pass the resulting nodes to this shared analysis layer.

## Contracts

- `SemanticEnvironment` combines an immutable `MathematicalContext`, predicate
  signatures, and an explicit `AssumptionSet`. The existing two-argument
  constructor and factory remain available and default to an empty assumption set.
- `PredicateDeclaration` describes an ordered argument signature. Predicates
  are separate from `FunctionType`: a predicate returns a proposition, not a
  mathematical value represented by `MathType`.
- `SemanticAnalyzer` checks expressions and propositions.
- `SemanticAnalysisResult` returns an optional inferred expression type and
  immutable diagnostics.
- `SemanticDiagnostic` carries a stable diagnostic code, severity, and
  human-readable message.

Diagnostics are data, not exceptions. Invalid user-authored mathematics is an
expected analysis outcome. Null API arguments and malformed declaration objects
remain programming errors and are rejected at the API boundary.

## Initial type rules

The checker currently supports scalar arithmetic:

- Integer literals infer `INTEGER`.
- Rational literals and finite exact decimal literals infer `RATIONAL`.
- Approximate floating-point literals infer `REAL`.
- Scalar arithmetic joins operand types using the numeric inclusion order.
- Integer division infers `RATIONAL`.
- Function calls resolve a declared `FunctionType`, check arity, and check
  argument types using safe scalar widening.
- Predicate applications resolve their dedicated signatures and check arity
  and argument types.
- Equality can compare scalar values across numeric embeddings. Ordering
  comparisons involving complex values are rejected.
- A non-negative numeric literal square root infers `REAL`; a negative real
  literal square root infers `COMPLEX`.
- A symbolic real square root infers `REAL` when an explicit non-negativity
  assumption is recognized. Otherwise it conservatively infers `COMPLEX` and
  emits a warning that the real-valued precondition is not established.
- A power with an integer exponent preserves the base scalar family, widening
  integer bases to rational to account for negative exponents. A non-integer or
  complex exponent is conservatively inferred as complex.

## Assumption-aware domain checks

The analyzer recognizes only explicit, structurally direct comparison
assumptions whose other side is the exact numeric zero literal:

- `x != 0` (or `0 != x`) establishes a symbolic denominator as non-zero.
- `x >= 0`, `x > 0`, `0 <= x`, or `0 < x` establishes a real symbol as
  non-negative for square-root type refinement.
- A literal zero denominator is an error.
- A symbolic or compound denominator produces a warning unless the direct
  non-zero assumption is present.

Warnings mean that a precondition is unknown, not that it is false; they do not
make `SemanticAnalysisResult.isValid()` false. Definite literal violations are
errors. The principal square root of a negative real literal is valid in the
complex domain and is therefore inferred as `COMPLEX`, not rejected.

These checks do not perform transitive reasoning, solve inequalities, rearrange
expressions, or prove arbitrary preconditions. Assumptions remain premises
supplied by the caller, not theorems proved by Mizan.

Vector/matrix operator rules, richer overload resolution, unit systems, and
broader domain inference are not implemented in this slice.

## Diagnostics and source provenance

The analyzer reports stable codes and messages but does not yet attach source
spans to individual diagnostics. Math IR currently has artifact-level
provenance, while expression nodes do not have stable node identities.
Source-local diagnostics should be added alongside a deliberate node identity
and provenance mapping design rather than guessed from structural equality.

## Non-goals

Semantic analysis is not numeric evaluation, symbolic simplification, CAS
execution, theorem proving, or proof validation. A successful result means only
that the current checks found no semantic errors under the supplied declarations;
it does not prove a proposition true.
