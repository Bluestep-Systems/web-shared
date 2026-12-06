package dev.bluestep.global.dto.passwordreset;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /password-resets/completions} (6.33.0): the code mailed by a reset request and the new password. The code
 * is single use, lives ten minutes, and takes ten wrong tries before it locks. {@link #toString()} leaves out the login,
 * the code and the password.
 *
 * @param login       as the request named the account
 * @param code        the six digits as typed
 * @param newPassword the new password; at most {@value #MAX_PASSWORD} characters read at all
 */
public record PasswordResetCompletionRequest(@NotNull @Size(max = PasswordResetRequest.MAX_LOGIN) String login,
		@NotNull @Size(max = MAX_CODE) String code, @NotNull @Size(max = MAX_PASSWORD) String newPassword) {

	/** The longest code read at all. */
	public static final int MAX_CODE = 20;

	/** The longest password read at all. */
	public static final int MAX_PASSWORD = 1000;

	public PasswordResetCompletionRequest {
		Objects.requireNonNull(login, "login");
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(newPassword, "newPassword");
	}

	/** Never the login, the code or the password. */
	@Override
	public String toString() {
		return "PasswordResetCompletionRequest[login=<redacted>, code=<redacted>, newPassword=<redacted>]";
	}
}
