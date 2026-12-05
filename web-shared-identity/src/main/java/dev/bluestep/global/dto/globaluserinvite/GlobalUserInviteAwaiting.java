package dev.bluestep.global.dto.globaluserinvite;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * The answer to {@link GlobalUserInviteAwaitingRequest} (6.30.0, CU-1k5g91btxjk).
 *
 * @param awaiting  whether an invitation made the account and is waiting for its confirmation now
 * @param invitedBy the inviter's name, when {@code awaiting} and web-global can name them
 */
public record GlobalUserInviteAwaiting(boolean awaiting, @Nullable String invitedBy) {

	/** Not waiting. */
	public static final GlobalUserInviteAwaiting NOT_AWAITING = new GlobalUserInviteAwaiting(false, null);

	/** {@link #invitedBy}, as an {@code Optional}. */
	public Optional<String> optInvitedBy() {
		return Optional.ofNullable(invitedBy);
	}
}
