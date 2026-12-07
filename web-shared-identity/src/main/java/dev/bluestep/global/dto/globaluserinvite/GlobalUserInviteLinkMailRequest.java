package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /console-global-user-invites/{id}/link-mails} (6.35.0, CU-1k5g91bu3c3, ruling 47): mails an invitation's
 * link to an address the Console names. web-global keeps only the secret's hash, so the Console hands back the secret it
 * was just given ({@link GlobalUserInviteCreated}); web-global sends nothing unless it is this invitation's. The address
 * may be the bound one or any other: sending elsewhere moves no binding, and the invitee must still prove the bound
 * address. The acting fleet super and their step-up ticket ride in headers.
 *
 * @param secret the link's secret, as {@link GlobalUserInviteCreated#secret()} answered it
 * @param email  where to mail the link
 */
public record GlobalUserInviteLinkMailRequest(
		@NotNull @Size(max = GlobalUserInvitationRequest.MAX_SECRET) String secret,
		@NotNull @Size(max = GlobalUserInviteCreateRequest.MAX_EMAIL) String email) {

	/** Requires both. */
	public GlobalUserInviteLinkMailRequest {
		Objects.requireNonNull(secret, "secret");
		Objects.requireNonNull(email, "email");
	}

	/** The secret and the address never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInviteLinkMailRequest[secret=<redacted>, email=<redacted>]";
	}
}
