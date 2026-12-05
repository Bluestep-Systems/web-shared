package dev.bluestep.global.dto.globaluserinvite;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * A code sent (6.30.0, CU-1k5g91btxjk): {@code POST /global-user-invitations/texts} for the phone, and the mailed code
 * once the mail relay works. A new code voids the last.
 *
 * @param sentTo        where it went, masked: {@code (•••) •••-1234} or {@code b***@example.com}
 * @param codeExpiresAt when this code dies
 */
public record GlobalUserInvitationCodeSent(String sentTo, OffsetDateTime codeExpiresAt) {

	/** Requires both. */
	public GlobalUserInvitationCodeSent {
		Objects.requireNonNull(sentTo, "sentTo");
		Objects.requireNonNull(codeExpiresAt, "codeExpiresAt");
	}
}
