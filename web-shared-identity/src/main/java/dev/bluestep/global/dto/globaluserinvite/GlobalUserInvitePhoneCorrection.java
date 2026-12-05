package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /console-global-user-invites/{id}/phone} (6.30.0, CU-1k5g91btxjk): a new bound phone, US or Canada, in any
 * common format. web-global voids the live text code, resets the phone proof and its send history; the link stays. The
 * answer is the invitation as it now stands. The acting fleet super and their step-up ticket ride in headers.
 *
 * @param phone the new number
 */
public record GlobalUserInvitePhoneCorrection(@NotNull @Size(max = GlobalUserInviteCreateRequest.MAX_PHONE) String phone) {

	/** Requires the number. */
	public GlobalUserInvitePhoneCorrection {
		Objects.requireNonNull(phone, "phone");
	}

	/** The number never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitePhoneCorrection[phone=<redacted>]";
	}
}
