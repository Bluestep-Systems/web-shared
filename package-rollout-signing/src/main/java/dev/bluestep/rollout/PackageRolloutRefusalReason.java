package dev.bluestep.rollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why web-global refused a call on its package-rollout surface before relaying it (6.42.0). The gateway branches on it;
 * the message beside it is for a log line.
 */
public enum PackageRolloutRefusalReason {

	/** No signature header. 403. */
	SIGNATURE_MISSING,

	/**
	 * The signature does not verify under any key web-global holds, or the claims it signs are malformed, issued in the
	 * future beyond the clock skew, or live longer than the policy allows. 403.
	 */
	SIGNATURE_INVALID,

	/** The claims' expiry has passed, beyond the clock skew. 403; the gateway signs again and retries. */
	SIGNATURE_EXPIRED,

	/** web-global holds no usable signing key, so nothing can be verified: every call is refused. 503. */
	SIGNING_UNCONFIGURED,

	/** The request asks for something the signed claims do not say (another package, commit, tag, pusher or push). 403. */
	CLAIMS_MISMATCH,

	/**
	 * The pusher is no longer an enabled fleet super, or the token the push came with is no longer live, theirs, or
	 * holding {@code registry:push}. 403. The gateway shows it as "pusher authority lost" and aborts the rollout (R-106).
	 */
	PUSHER_AUTHORITY_LOST,

	/** A value this reader does not know: what one added later binds as. Never sent; a reader treats it as refused. */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static PackageRolloutRefusalReason fromWire(String name) {
		for (PackageRolloutRefusalReason value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
