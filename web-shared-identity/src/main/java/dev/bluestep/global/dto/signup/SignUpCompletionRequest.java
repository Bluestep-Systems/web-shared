package dev.bluestep.global.dto.signup;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /sign-ups/completions} (6.51.0): the code mailed by a sign-up request, who the person is, and their
 * password. The code is single use, lives ten minutes, and takes ten wrong tries before it locks. The sizes here are
 * only how much is read at all; the rules are web-global's, answered as a {@link SignUpRefusal}. {@link #toString()}
 * prints none of its members.
 *
 * @param email     the address the request named
 * @param code      the six digits as typed
 * @param username  {@value #USERNAME_PATTERN} once trimmed ({@link SignUpRefusal.Reason#USERNAME_INVALID}); unique, case
 *                  ignored ({@link SignUpRefusal.Reason#USERNAME_TAKEN})
 * @param firstName 1 to {@value #MAX_NAME} characters once trimmed ({@link SignUpRefusal.Reason#NAME_INVALID})
 * @param lastName  1 to {@value #MAX_NAME} characters once trimmed ({@link SignUpRefusal.Reason#NAME_INVALID})
 * @param password  the account's password; at most {@value #MAX_PASSWORD} characters read at all
 */
public record SignUpCompletionRequest(@NotNull @Size(max = SignUpStartRequest.MAX_EMAIL) String email,
		@NotNull @Size(max = MAX_CODE) String code, @NotNull @Size(max = MAX_FIELD) String username,
		@NotNull @Size(max = MAX_FIELD) String firstName, @NotNull @Size(max = MAX_FIELD) String lastName,
		@NotNull @Size(max = MAX_PASSWORD) String password) {

	/** The longest code read at all. */
	public static final int MAX_CODE = 20;

	/** The longest password read at all. */
	public static final int MAX_PASSWORD = 1000;

	/** The longest username or name read at all; the rules are {@link #USERNAME_PATTERN} and {@link #MAX_NAME}. */
	public static final int MAX_FIELD = 1000;

	/** The longest first or last name, the {@code globaluser} columns' width. */
	public static final int MAX_NAME = 30;

	/** A username: 3 to 50 letters, digits, dots, dashes or underscores, as the Console's profile edit takes. */
	public static final String USERNAME_PATTERN = "^[A-Za-z0-9._-]{3,50}$";

	public SignUpCompletionRequest {
		Objects.requireNonNull(email, "email");
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(username, "username");
		Objects.requireNonNull(firstName, "firstName");
		Objects.requireNonNull(lastName, "lastName");
		Objects.requireNonNull(password, "password");
	}

	/** Never the address, the code or the password, nor who the person is. */
	@Override
	public String toString() {
		return "SignUpCompletionRequest[email=<redacted>, code=<redacted>, username=<redacted>, firstName=<redacted>, "
				+ "lastName=<redacted>, password=<redacted>]";
	}
}
