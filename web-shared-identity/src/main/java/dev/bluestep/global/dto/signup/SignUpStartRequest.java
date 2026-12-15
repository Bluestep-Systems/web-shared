package dev.bluestep.global.dto.signup;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /sign-ups/requests} (6.51.0): mail a sign-up code to {@code email}, or "you already have an account" when
 * an enabled account holds it confirmed. {@code 202} {@link SignUpStarted} either way (see the package); a string that
 * is not one plain address is {@link SignUpRefusal.Reason#EMAIL_INVALID}. {@link #toString()} leaves the address out.
 *
 * @param email the address the person wants the account under; trimmed, case ignored
 */
public record SignUpStartRequest(@NotNull @Size(max = MAX_EMAIL) String email) {

	/** The longest address read at all. */
	public static final int MAX_EMAIL = 254;

	public SignUpStartRequest {
		Objects.requireNonNull(email, "email");
	}

	/** Never the address. */
	@Override
	public String toString() {
		return "SignUpStartRequest[email=<redacted>]";
	}
}
