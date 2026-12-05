package dev.bluestep.global.dto.passwordreset;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /password-resets/requests} (6.33.0): mail a reset code to the account {@code login} names. Always
 * {@code 202} with no body (see the package). {@link #toString()} leaves the login out: it may be an address.
 *
 * @param login a username, or an address that is the confirmed address of one or more accounts; trimmed, case ignored
 */
public record PasswordResetRequest(@NotNull @Size(max = MAX_LOGIN) String login) {

	/** The longest login read at all. */
	public static final int MAX_LOGIN = 254;

	public PasswordResetRequest {
		Objects.requireNonNull(login, "login");
	}

	/** Never the login. */
	@Override
	public String toString() {
		return "PasswordResetRequest[login=<redacted>]";
	}
}
