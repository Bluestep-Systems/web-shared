package dev.bluestep.global.dto.globaluserinvite;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * The single sign-on ticket an invitation's start makes (6.23.0). The gateway puts it in the browser's HttpOnly
 * cookie and keeps nothing; web-global keeps only its SHA-256. Only {@link #provider}'s callback redeems it, once.
 *
 * @param ticket    32 random bytes, base64url without padding
 * @param provider  the provider whose callback may redeem it
 * @param expiresAt when it stops being redeemable
 */
public record GlobalUserInvitationSsoTicket(String ticket, String provider, OffsetDateTime expiresAt) {

	/** Requires every member. */
	public GlobalUserInvitationSsoTicket {
		Objects.requireNonNull(ticket, "ticket");
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(expiresAt, "expiresAt");
	}

	/** The ticket never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationSsoTicket[ticket=<redacted>, provider=" + provider + ", expiresAt=" + expiresAt
				+ "]";
	}
}
