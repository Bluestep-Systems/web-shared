package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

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
 * @param tenantId 6.30.0: the ID token's tenant ({@code tid}) when the provider has one (Microsoft), which the gateway
 *                 has already checked against the issuer's; absent for a provider without tenants. An invitation that
 *                 requires a tenant refuses an acceptance without it {@code WRONG_TENANT}
 *
 * <p>6.30.0 (CU-1k5g91btxjk) changes what an acceptance does for a bound invitation: it proves the email (the verified
 * address must be the bound one, case ignored, else {@code EMAIL_MISMATCH}), and makes the switched-off account only
 * when the phone is proven too. Its answer is then the {@link GlobalUserInvitation} as it now stands, not
 * {@link GlobalUserInvitationAccepted}, and nobody is signed in. {@code tenantId} is left off the wire when absent.</p>
 */
public record GlobalUserInvitationSsoAcceptRequest(
		@NotNull @Size(max = GlobalUserInvitationRequest.MAX_SECRET) String ticket,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String provider,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String issuer,
		@NotNull @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD) String subject,
		@NotNull @Size(max = MAX_EMAIL) String email,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable @Size(max = GlobalUserInvitationSsoTicketRequest.MAX_FIELD)
		String tenantId) {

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

	/** The 6.23.0 request: no tenant. */
	public GlobalUserInvitationSsoAcceptRequest(String ticket, String provider, String issuer, String subject,
			String email) {
		this(ticket, provider, issuer, subject, email, null);
	}

	/** {@link #tenantId}, as an {@code Optional}. */
	public Optional<String> optTenantId() {
		return Optional.ofNullable(tenantId);
	}

	/** Neither the ticket, the subject nor the address in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationSsoAcceptRequest[ticket=<redacted>, provider=" + provider + ", issuer=" + issuer
				+ ", subject=<redacted>, email=<redacted>, tenantId=" + tenantId + "]";
	}
}
