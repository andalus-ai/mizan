# Propositions and Assumptions

## Expressions versus propositions

A `MathExpression` denotes a mathematical object or value. A `Proposition`
denotes a statement with a truth value. A comparison such as (x < 3) is
therefore a proposition whose operands are expressions; it is not itself a
numeric expression.

The initial proposition model includes:
- Comparisons between expressions.
- Predicate applications identified by stable `SymbolId` values.
- Logical composition with NOT, AND, OR, IMPLIES, and IFF.
- Explicit TRUE and FALSE constants.

Logical nodes enforce arity: NOT is unary and the remaining connectives are
binary. Larger formulas are composed as trees. The IR preserves structure and
does not evaluate propositions or infer their truth.

## Assumptions

An `Assumption` is a named premise accepted for a reasoning task. It contains
a stable `AssumptionId`, a proposition, and optional descriptive metadata.
An `AssumptionSet` is immutable and rejects duplicate identities.

Assumptions are not proven theorems. They must remain distinguishable from
results returned by a verification backend. A future verification layer will
carry proof status and proof artifacts separately.

## Deliberate limits

This slice does not implement theorem proving, proposition evaluation,
quantifiers, binders, proof terms, or source provenance. Predicate declarations
and arity/type checking are resolved by the interpretation layer. Quantifiers
and binding semantics need a dedicated design before being added to the core IR.
