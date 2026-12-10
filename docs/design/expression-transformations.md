# Expression Transformation

## Module boundary

The `:core:mizan-transformation` module depends on `:core:mizan-math-ir`
and owns read-only expression traversal, immutable expression transformation,
rewrite-rule contracts, and bounded rewrite orchestration. It does not depend on
Interpretation, a CAS, Lean, Aljabr, or parser implementations.

## Core contracts

- `MathExpressionVisitor<R, C>` provides explicit dispatch for every current
  Math IR expression node and passes caller-owned context to visitor methods.
- `MathExpressionTransformer` supplies immutable recursive defaults. It
  returns the original node when children are unchanged and rebuilds only
  changed paths.
- `RewriteRule` describes one local rewrite with a stable identifier,
  structural match, explicit precondition check, and replacement operation.
- `PreconditionResult` is three-valued: `SATISFIED`, `NOT_SATISFIED`, or
  `UNKNOWN`. Only `SATISFIED` authorizes a rewrite.
- `RewriteContext` carries an immutable set of explicit assumptions. It does
  not infer missing facts or prove assumptions.
- `TransformationPipeline` runs rules in declaration order, post-order over
  expression trees, and permits at most one successful rewrite per node per
  pass. Later passes revisit the changed tree until it stabilizes.

## Determinism and safety

A pipeline has positive maximum pass and rewrite-step budgets. It detects
previously visited structural expression states and accepts a caller-supplied
cancellation signal. Rules must be deterministic and side-effect-free for a
pipeline run to be reproducible. A rule that cannot establish its preconditions
is skipped and produces a diagnostic; unknown is never interpreted as true.

A transformation result reports one of:

- `COMPLETED`: a fixed point was reached.
- `MAX_PASSES_REACHED`: the pass budget ended before a fixed point.
- `MAX_STEPS_REACHED`: the rewrite-step budget was exhausted.
- `CYCLE_DETECTED`: a previously visited expression state reappeared.
- `CANCELLED`: the caller requested cancellation.

The result includes an ordered trace with pass number, rule ID, deterministic
expression path, and before/after nodes. Diagnostics report skipped preconditions
and terminal execution conditions.

## Provenance

Expression nodes do not have stable node identities. The pipeline therefore
accepts optional artifact-level input provenance and a caller-assigned output
artifact ID. The derived artifact preserves the source references and records
the input artifact as its direct parent. This keeps lineage explicit without
attaching metadata to every expression node or guessing correspondence by
structural equality.

The workspace remains responsible for artifact ID allocation, revision
management, and validation of indirect lineage cycles. A partial result still
carries lineage to its input; its non-completed status must be considered by the
caller.

## Deliberate limits

The initial pipeline is a general expression rewriter, not a built-in algebra
system. It ships no default simplification rules and makes no claim that a rule
is mathematically valid merely because it implements the interface. Rule authors
are responsible for matching the intended domain and stating preconditions
conservatively. CAS suggestions remain untrusted until checked independently.

Proposition rewriting, source-span-aware node diagnostics, parallel rewriting,
and automatic proof of rewrite equivalence are outside this initial slice.
