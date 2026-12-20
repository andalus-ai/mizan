package ai.andalus.mizan.verification;

/**
 * Outcome of a verification attempt.
 *
 * <p>{@link #NOT_PROVED} means the provider completed its attempt but did not
 * establish the proposition. It does not mean that the proposition is false.
 * A counterexample/refutation is a separate capability and is not represented
 * by this initial contract.</p>
 */
public enum VerificationStatus {
    PROVED,
    NOT_PROVED,
    INCONCLUSIVE,
    UNSUPPORTED,
    FAILED,
    CANCELLED
}
