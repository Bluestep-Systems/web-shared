package dev.bluestep.rollout;

import java.util.Objects;

/**
 * web-global's refusal of a package-rollout call it would not relay (6.42.0): the body of its 403 or 503.
 *
 * @param reason  why, for the gateway to branch on
 * @param message why, in words, one line; never a key, token hash or signature
 */
public record PackageRolloutRefusal(PackageRolloutRefusalReason reason, String message) {

	/** Requires both. */
	public PackageRolloutRefusal {
		Objects.requireNonNull(reason, "reason");
		Objects.requireNonNull(message, "message");
	}
}
