package ai.andalus.mizan.lean;

import ai.andalus.mizan.verification.VerificationRequest;

/**
 * Converts a provider-neutral request into a complete Lean theorem source.
 *
 * <p>The returned source must declare the requested proposition under the
 * request's assumptions and include a proof term. Throw
 * {@link UnsupportedOperationException} when the formalizer cannot represent
 * the request. The formalizer is a trusted boundary: the process adapter can
 * check Lean's source, but cannot independently prove that source faithfully
 * encodes the original Math IR proposition.</p>
 */
@FunctionalInterface
public interface LeanSourceFormalizer {

    LeanSource formalize(VerificationRequest request) throws Exception;
}
