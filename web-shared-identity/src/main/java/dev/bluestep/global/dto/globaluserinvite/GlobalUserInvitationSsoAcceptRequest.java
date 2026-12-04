package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /global-user-invitations/sso-acceptances} (6.23.0): the gateway's single sign-on callback redeems a
 * ticket with the identity the provider verified, and web-global makes the invitation's account with that identity
 * linked and that address, all or nothing, and spends the link.
 *
 * <p>The ticket is spent (deleted) on success and on every refusal that a retry with the same ticket could not
 * change: {@code EMAIL_UNVERIFIED}, {@code EMAIL_TAKEN}, {@code IDENTITY_LINKED}, {@code USERNAME_TAKEN} and every
 * {@code INVITE_*}. It is kept on {@code TENANT_UNAVAILABLE} and {@code ENDORSEMENTS_UNAVAILABLE}, so a retry within
 * its 10 minutes can finish, and on {@code TICKET_EXPIRED} and {@code INVALID_REQUEST}, which name no live ticket of
 * this provider.</p>
 *
 * @param ticket   the ticket the browser's cookie held
 * @param provider the provider whose callback this is; a ticket for another is refused
 * @param issuer   the ID token's {@code iss}, as the gateway's provider accepted it
 * @param subject  the ID token's {@code sub}
 * @param email    the address the provider verified for the identity; empty when the provider verified none, which
 *                 spends the ticket and is refused {@code EMAIL_UNVERIFIED}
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
