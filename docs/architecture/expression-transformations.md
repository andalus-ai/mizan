# Expression and Proposition Transformation Architecture

## Separate responsibilities

- **Visitor:** read-only traversal and inspection.
- **Transformer:** immutable structural transformation.
- **Rewrite rule:** one mathematical rewrite with explicit applicability and preconditions.
- **Pipeline:** bounded orchestration of expression rewrites and trace collection.
- **Rule pack:** optional collection of concrete rules, layered on top of the generic transformation API.

Do not combine parsing, type checking, simplification, formalization, proof construction, and numerical evaluation in one processor.

## Expression transformation

The expression visitor and transformer operate on Math IR expression trees. The transformer recursively processes expression children, reuses unchanged nodes, and rebuilds only changed paths. The expression rewrite pipeline provides deterministic post-order rule application, explicit preconditions, execution bounds, cancellation, cycle detection, diagnostics, traces, and optional artifact-level provenance propagation.

The optional arithmetic rule module provides exact numeric literal folding. It does not define general symbolic identities or approximate arithmetic policy.

## Proposition transformation

Propositions have a distinct structural visitor and transformer because they form a separate Math IR hierarchy.

- PropositionVisitor dispatches comparison, predicate, logical, and truth-constant propositions.
- PropositionTransformer recursively transforms logical operands.
- Expressions embedded in comparisons and predicate arguments are delegated through transformExpression, allowing callers to reuse MathExpressionTransformer.
- Both transformers preserve object identity for unchanged nodes and rebuild only changed paths.

This proposition transformer is structural. It does not decide whether a proposition is true, simplify logical identities, derive consequences from assumptions, construct proof terms, or claim equivalence. The proposition visitor/transformer is intentionally not yet a second rewrite pipeline. A future proposition rewrite pipeline should be introduced only when there are concrete rules, trace, budget, and proof/equivalence semantics to justify it.

## Correctness requirements

A rewrite must identify the assumptions and domain conditions under which it is valid. For example, simplifying sqrt(x^2) to x is not generally valid over the reals; without a non-negativity assumption the result is |x|.

Distinguish:
- **Established equivalent:** justified under the current context.
- **Conditional:** valid only if additional conditions hold.
- **Unverified proposal:** suggested by a provider but not established by Mizan.

A CAS suggestion must not be silently promoted to a formally verified result. A structurally transformed proposition is not automatically logically equivalent to its input.

## Future rule design

Add symbolic identities only after Math IR and semantic analysis can establish the necessary scalar type, domain, and operator semantics. Keep proof-producing transformations separate from ordinary structural rewriting. In particular, do not assume that an arbitrary binary operation is commutative or that floating-point reassociation preserves results.
