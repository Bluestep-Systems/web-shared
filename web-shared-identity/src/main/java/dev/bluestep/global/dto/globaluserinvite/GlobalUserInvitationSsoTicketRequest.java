package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /global-user-invitations/sso-tickets} (6.23.0): the invitee starts making the account with single sign-on.
 * web-global opens the invitation, checks the names (the username free, case ignored), and answers a ticket good for
 * {@value #TICKET_SECONDS} seconds that only the provider named here may redeem.
 *
 * @param secret    the link's secret
 * @param provider  the gateway's single sign-on provider id ({@value #PROVIDER_PATTERN})
 * @param username  {@value #USERNAME_PATTERN}: 3 to 64 letters, digits, dots, dashes or underscores
 * @param firstName 1 to {@value #MAX_NAME} characters, not blank
 * @param lastName  1 to {@value #MAX_NAME} characters, not blank
 */
public record GlobalUserInvitationSsoTicketRequest(
		@NotNull @Size(max = GlobalUserInvitationRequest.MAX_SECRET) String secret,
		@NotNull @Size(max = MAX_FIELD) String provider,
		@NotNull @Size(max = MAX_FIELD) String username,
		@NotNull @Size(max = MAX_FIELD) String firstName,
		@NotNull @Size(max = MAX_FIELD) String lastName) {

	/** A username the invitee may choose. */
	public static final String USERNAME_PATTERN = "^[A-Za-z0-9._-]{3,64}$";

	/** A provider id. */
	public static final String PROVIDER_PATTERN = "^[a-z0-9-]{1,40}$";

	/** The longest first or last name, in characters. */
	public static final int MAX_NAME = 100;

	/** The longest any member binds at all. */
	public static final int MAX_FIELD = 1000;

	/** How long a ticket lives: ten minutes. */
	public static final long TICKET_SECONDS = 600L;

	/** Requires every member. */
	public GlobalUserInvitationSsoTicketRequest {
		Objects.requireNonNull(secret, "secret");
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(username, "username");
		Objects.requireNonNull(firstName, "firstName");
		Objects.requireNonNull(lastName, "lastName");
	}

	/** The secret never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationSsoTicketRequest[secret=<redacted>, provider=" + provider + ", username=" + username
				+ ", firstName=" + firstName + ", lastName=" + lastName + "]";
	}
}
