package ai.andalus.mizan.verification;

/**
 * Service-provider contract for a formal verification engine.
 *
 * <p>Implementations must check the exact proposition and assumptions in the
 * request. They must not report {@link VerificationStatus#PROVED} unless the
 * provider's trusted verification mechanism accepted the submitted proof and
 * the returned artifact is bound to that request. Runtime/tool failures should
 * be represented as {@link VerificationStatus#FAILED}; unsupported requests
 * should use {@link VerificationStatus#UNSUPPORTED}.</p>
 *
 * <p>Implementations must honor an optional request timeout where their
 * execution model permits it, and must document any limitation. Provider IDs
 * are stable, non-blank identifiers suitable for configuration and audit
 * records.</p>
 */
public interface VerificationProvider {

    /** Stable identifier, for example {@code lean4}. */
    String providerId();

    /** Performs one verification attempt. */
    VerificationResult verify(VerificationRequest request);
}
