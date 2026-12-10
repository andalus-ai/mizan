# Interpretation: Initial Semantic Analysis

## Responsibility

The `mizan-interpretation` module consumes Math IR and checks whether its
existing semantic nodes are meaningful under a supplied declaration
environment. It does not parse LaTeX or natural language, rewrite expressions,
evaluate formulas, or prove propositions.

The module depends on `mizan-math-ir`; Math IR does not depend on
Interpretation. Syntax-specific front ends will eventually translate source
syntax into Math IR and pass the resulting nodes to this shared analysis layer.

## Contracts

- `SemanticEnvironment` combines an immutable `MathematicalContext` with
  predicate signatures.
- `PredicateDeclaration` describes an ordered argument signature. Predicates
  are separate from `FunctionType`: a predicate returns a proposition, not a
  mathematical value represented by `MathType`.
- `SemanticAnalyzer` checks expressions and propositions.
- `SemanticAnalysisResult` returns an optional inferred expression type and
  immutable diagnostics.
- `SemanticDiagnostic` carries a stable diagnostic code, severity, and
  human-readable message.

Diagnostics are data, not exceptions. Invalid user-authored mathematics is an
expected analysis outcome. Null API arguments and malformed declaration
objects remain programming errors and are rejected at the API boundary.

## Initial type rules

The initial checker intentionally supports scalar arithmetic:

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
- Square root is conservatively inferred as `COMPLEX` because the current
  context model does not prove a real operand non-negative.
- A power with an integer exponent preserves the base scalar family, widening
  integer bases to rational to account for negative exponents. A non-integer or
  complex exponent is conservatively inferred as complex.

Vector/matrix operator rules, richer overload resolution, unit systems,
assumption-driven refinement, and domain-specific precondition checks are not
implemented in this slice. In particular, type inference does not prove that a
division denominator is nonzero or that an expression satisfies a declared
numeric domain.

## Assumption-aware domain checks\n\nThe analyzer recognizes only explicit, structurally direct comparison assumptions\nwhose other side is the exact numeric zero literal. It does not infer facts from\ncompound formulas, chained inequalities, arithmetic rearrangement, or other\nassumptions. Assumptions remain premises supplied by the caller, not theorems\nproved by Mizan.\n\nDefinite violations (currently literal division by zero and a negative real\nsquare-root literal) are errors. Unknown domain conditions are warnings and do\nnot make `SemanticAnalysisResult.isValid()` false. This distinction avoids\nmisrepresenting missing information as a mathematical contradiction.\n\n## Diagnostics and source provenance

This first version reports stable codes and messages but does not yet attach
source spans to individual diagnostics. The Math IR currently has artifact-level
provenance, while its expression nodes do not have stable node identities.
Source-local diagnostics should be added alongside a deliberate node identity
and provenance mapping design rather than guessed from structural equality.

## Non-goals

Semantic analysis is not numeric evaluation, symbolic simplification, CAS
execution, theorem proving, or proof validation. A successful result means
only that the current checks found no semantic errors under the supplied
declarations; it does not prove a proposition true.
