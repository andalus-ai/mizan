package ai.andalus.mizan.math.ir.proposition;

/** Root of immutable statements that can have a truth value. */
public sealed interface Proposition
        permits ComparisonProposition, PredicateProposition,
                LogicalProposition, TruthProposition {
}
