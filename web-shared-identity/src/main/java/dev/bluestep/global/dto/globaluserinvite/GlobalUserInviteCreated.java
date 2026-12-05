package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

/**
 * What a create answers (6.23.0): the invitation, and its link's secret, the only time it is ever answered. web-global
 * keeps only its SHA-256.
 *
 * @param invite the invitation as the Console lists it
 * @param secret the link's secret: 32 random bytes, base64url without padding ({@value
 *               GlobalUserInvitationRequest#SECRET_PATTERN})
 */
public record GlobalUserInviteCreated(GlobalUserInvite invite, String secret) {

	/** Requires both. */
	public GlobalUserInviteCreated {
		Objects.requireNonNull(invite, "invite");
		Objects.requireNonNull(secret, "secret");
	}

	/** The secret never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInviteCreated[invite=" + invite + ", secret=<redacted>]";
	}
}
