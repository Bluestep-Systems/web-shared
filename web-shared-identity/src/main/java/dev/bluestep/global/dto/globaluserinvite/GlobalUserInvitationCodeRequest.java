package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /global-user-invitations/text-checks} (6.30.0, CU-1k5g91btxjk): the invitee types back the code texted to
 * the bound phone. Any string binds; one that is not six digits is simply wrong.
 *
 * @param secret the link's secret
 * @param code   the code as typed
 */
public record GlobalUserInvitationCodeRequest(
		@NotNull @Size(max = GlobalUserInvitationRequest.MAX_SECRET) String secret,
		@NotNull @Size(max = MAX_CODE) String code) {

	/** A code: six digits, leading zeros kept. */
	public static final String CODE_PATTERN = "^[0-9]{6}$";

	/** The longest code web-global reads at all. */
	public static final int MAX_CODE = 20;

	/** Requires both. */
	public GlobalUserInvitationCodeRequest {
		Objects.requireNonNull(secret, "secret");
		Objects.requireNonNull(code, "code");
	}

	/** Neither the secret nor the code in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationCodeRequest[secret=<redacted>, code=<redacted>]";
	}
}
