package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * The account an invitation made (6.23.0).
 *
 * @param user     its key
 * @param username the username the invitee chose
 */
public record GlobalUserInvitationAccepted(GlobalUserKey user, String username) {

	/** Requires both. */
	public GlobalUserInvitationAccepted {
		Objects.requireNonNull(user, "user");
		Objects.requireNonNull(username, "username");
	}
}
