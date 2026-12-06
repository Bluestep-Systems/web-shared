package dev.bluestep.global.dto.signincode;

import java.util.Objects;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * {@code POST /sign-in-codes} (6.33.0): mail {@code code} to {@code user}'s own address. {@link #toString()} leaves the
 * code out.
 *
 * @param user    the account signing in
 * @param code    six digits, leading zeros kept
 * @param minutes how long the code lives, for the mail's text: 1 to 99
 */
public record SignInCodeMailRequest(@NotNull GlobalUserKey user, @NotNull @Pattern(regexp = CODE_PATTERN) String code,
		@Min(1) @Max(99) int minutes) {

	/** Six digits. */
	public static final String CODE_PATTERN = "^[0-9]{6}$";

	public SignInCodeMailRequest {
		Objects.requireNonNull(user, "user");
		Objects.requireNonNull(code, "code");
	}

	/** Never the code. */
	@Override
	public String toString() {
		return "SignInCodeMailRequest[user=" + user + ", code=<redacted>, minutes=" + minutes + "]";
	}
}
