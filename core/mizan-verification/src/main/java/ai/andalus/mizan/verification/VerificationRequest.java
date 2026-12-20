package ai.andalus.mizan.verification;

import ai.andalus.mizan.math.ir.assumption.AssumptionSet;
import ai.andalus.mizan.math.ir.proposition.Proposition;
import ai.andalus.mizan.math.ir.provenance.ArtifactProvenance;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * Provider-neutral request to prove a proposition under an explicit set of
 * assumptions.
 *
 * <p>The proposition is the goal, not an assertion that the goal is already
 * true. Assumptions are premises supplied to the provider and are not
 * themselves certified by this request.</p>
 */
public record VerificationRequest(
        Proposition proposition,
        AssumptionSet assumptions,
        Optional<ArtifactProvenance> provenance,
        Optional<Duration> timeout) {

    public VerificationRequest {
        Objects.requireNonNull(proposition, "proposition");
        Objects.requireNonNull(assumptions, "assumptions");
        provenance = Objects.requireNonNull(provenance, "provenance");
        timeout = Objects.requireNonNull(timeout, "timeout");
        timeout.ifPresent(value -> {
            if (value.isZero() || value.isNegative()) {
                throw new IllegalArgumentException("timeout must be positive");
            }
        });
    }

    public VerificationRequest(Proposition proposition, AssumptionSet assumptions) {
        this(proposition, assumptions, Optional.empty(), Optional.empty());
    }

    public VerificationRequest(Proposition proposition) {
        this(proposition, AssumptionSet.empty());
    }

    public VerificationRequest withTimeout(Duration timeout) {
        return new VerificationRequest(
                proposition, assumptions, provenance, Optional.of(timeout));
    }
}
