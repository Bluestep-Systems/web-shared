package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /my-account/email-change/confirmation} (6.33.0, CU-1k5g91btxz7): the code mailed to the new address, as
 * typed. Right, it sets the account's email to the pending address, marked confirmed, and tells the old address; wrong,
 * {@code CODE_INVALID} with the tries left, and after the last one {@code CODE_LOCKED} until a new change is asked for.
 * Single use. Answers the account's own view ({@link MyAccountResponse}). {@link #toString()} leaves the code out.
 *
 * @param code the six digits as typed
 */
public record MyEmailConfirmRequest(@NotNull @Size(max = MAX_CODE) String code) {

	/** The longest code read at all. */
	public static final int MAX_CODE = 20;

	/** Six digits, leading zeros kept. */
	public static final String CODE_PATTERN = "^[0-9]{6}$";

	public MyEmailConfirmRequest {
		Objects.requireNonNull(code, "code");
	}

	/** Never the code. */
	@Override
	public String toString() {
		return "MyEmailConfirmRequest[code=<redacted>]";
	}
}
