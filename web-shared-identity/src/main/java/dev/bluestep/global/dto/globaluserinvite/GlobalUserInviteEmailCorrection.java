package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /console-global-user-invites/{id}/email} (6.30.0, CU-1k5g91btxjk): a new bound address. web-global
 * replaces the link's secret (the old link opens nothing; the answer is {@link GlobalUserInviteCreated}, the new secret
 * once), resets the email proof and drops any single sign-on ticket or identity it held. The phone proof stays. The
 * acting fleet super and their step-up ticket ride in headers.
 *
 * @param email the new address
 */
public record GlobalUserInviteEmailCorrection(@NotNull @Size(max = GlobalUserInviteCreateRequest.MAX_EMAIL) String email) {

	/** Requires the address. */
	public GlobalUserInviteEmailCorrection {
		Objects.requireNonNull(email, "email");
	}

	/** The address never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInviteEmailCorrection[email=<redacted>]";
	}
}
