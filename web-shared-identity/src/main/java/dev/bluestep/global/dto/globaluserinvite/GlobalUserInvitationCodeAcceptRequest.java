package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /global-user-invitations/code-acceptances} (6.30.0, CU-1k5g91btxjk): the email proof by the code mailed to
 * the bound address, with the names and the password the invitee chose. The phone must already be proven
 * ({@code PHONE_UNPROVEN} otherwise), so no password ever waits on an invitation: when this proof lands, the account is
 * made, switched off, with this password.
 *
 * @param secret    the link's secret
 * @param username  as {@link GlobalUserInvitationSsoTicketRequest#USERNAME_PATTERN}
 * @param firstName 1 to {@value GlobalUserInvitationSsoTicketRequest#MAX_NAME} characters
 * @param lastName  1 to {@value GlobalUserInvitationSsoTicketRequest#MAX_NAME} characters
 * @param code      the mailed code as typed
 * @param password  the account's password
 */
public record GlobalUserInvitationCodeAcceptRequest(
		@NotNull @Size(max = GlobalUserInvitationRequest.MAX_SECRET) String secret,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String username,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String firstName,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String lastName,
		@NotNull @Size(max = GlobalUserInvitationCodeRequest.MAX_CODE) String code,
		@NotNull @Size(max = MAX_PASSWORD) String password) {

	/** The longest password web-global reads at all. */
	public static final int MAX_PASSWORD = 1000;

	/** Requires every member. */
	public GlobalUserInvitationCodeAcceptRequest {
		Objects.requireNonNull(secret, "secret");
		Objects.requireNonNull(username, "username");
		Objects.requireNonNull(firstName, "firstName");
		Objects.requireNonNull(lastName, "lastName");
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(password, "password");
	}

	/** The secret, the code and the password never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationCodeAcceptRequest[secret=<redacted>, username=" + username + ", firstName="
				+ firstName + ", lastName=" + lastName + ", code=<redacted>, password=<redacted>]";
	}
}
