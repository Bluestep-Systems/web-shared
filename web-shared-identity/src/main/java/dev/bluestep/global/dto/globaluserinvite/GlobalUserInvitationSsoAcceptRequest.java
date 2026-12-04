package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /global-user-invitations/sso-acceptances} (6.23.0): the gateway's single sign-on callback redeems a
 * ticket with the identity the provider verified. web-global spends the ticket whatever comes of it, then makes the
 * invitation's account with that identity linked and that address, all or nothing, and spends the link.
 *
 * @param ticket   the ticket the browser's cookie held
 * @param provider the provider whose callback this is; a ticket for another is refused
 * @param issuer   the ID token's {@code iss}, as the gateway's provider accepted it
 * @param subject  the ID token's {@code sub}
 * @param email    the address the provider verified for the identity
 */
public record GlobalUserInvitationSsoAcceptRequest(
		@NotNull @Size(max = GlobalUserInvitationRequest.MAX_SECRET) String ticket,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String provider,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String issuer,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String subject,
		@NotNull @Size(max = MAX_EMAIL) String email) {

	/** The longest address. */
	public static final int MAX_EMAIL = 254;

	/** Requires every member. */
	public GlobalUserInvitationSsoAcceptRequest {
		Objects.requireNonNull(ticket, "ticket");
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(issuer, "issuer");
		Objects.requireNonNull(subject, "subject");
		Objects.requireNonNull(email, "email");
	}

	/** Neither the ticket nor the subject in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationSsoAcceptRequest[ticket=<redacted>, provider=" + provider + ", issuer=" + issuer
				+ ", subject=<redacted>, email=" + email + "]";
	}
}
