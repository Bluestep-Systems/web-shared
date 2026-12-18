package dev.bluestep.global.dto.signup;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /sign-ups/provider-completions} (6.60.0): the code mailed by a sign-up request, who the person is, and
 * the identity a single sign-on provider proved in place of a password. The account is made with no password and that
 * identity linked, so it signs in through the provider from then on. The provider's own word on the address is never
 * sent and never counts: the code proves it, as in {@link SignUpCompletionRequest}, whose code rules and name rules
 * these are. The sizes here are only how much is read at all; the rules are web-global's, answered as a
 * {@link SignUpRefusal}. {@link #toString()} prints only the provider.
 *
 * @param email     the address the request named
 * @param code      the six digits as typed
 * @param username  {@value SignUpCompletionRequest#USERNAME_PATTERN} once trimmed
 *                  ({@link SignUpRefusal.Reason#USERNAME_INVALID}); unique, case ignored
 *                  ({@link SignUpRefusal.Reason#USERNAME_TAKEN})
 * @param firstName 1 to {@value SignUpCompletionRequest#MAX_NAME} characters once trimmed
 *                  ({@link SignUpRefusal.Reason#NAME_INVALID})
 * @param lastName  1 to {@value SignUpCompletionRequest#MAX_NAME} characters once trimmed
 *                  ({@link SignUpRefusal.Reason#NAME_INVALID})
 * @param provider  the provider's id as the gateway names it ({@code microsoft}, {@code google}); the issuer must be
 *                  one of its own
 * @param issuer    the ID token's {@code iss}, exactly as the token carries it
 * @param subject   the ID token's {@code sub}, exactly; an identity an account already carries is
 *                  {@link SignUpRefusal.Reason#IDENTITY_LINKED}
 */
public record SignUpProviderCompletionRequest(@NotNull @Size(max = SignUpStartRequest.MAX_EMAIL) String email,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_CODE) String code,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_FIELD) String username,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_FIELD) String firstName,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_FIELD) String lastName,
		@NotBlank @Size(max = MAX_PROVIDER) String provider, @NotBlank @Size(max = MAX_IDENTITY) String issuer,
		@NotBlank @Size(max = MAX_IDENTITY) String subject) {

	/** The longest provider id read at all. */
	public static final int MAX_PROVIDER = 100;

	/** The longest issuer or subject, as {@link dev.bluestep.global.dto.globaluserrecord.LinkedAccount} holds them. */
	public static final int MAX_IDENTITY = 1000;

	public SignUpProviderCompletionRequest {
		Objects.requireNonNull(email, "email");
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(username, "username");
		Objects.requireNonNull(firstName, "firstName");
		Objects.requireNonNull(lastName, "lastName");
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(issuer, "issuer");
		Objects.requireNonNull(subject, "subject");
	}

	/** Never the address, the code, the issuer or the subject, nor who the person is. */
	@Override
	public String toString() {
		return "SignUpProviderCompletionRequest[email=<redacted>, code=<redacted>, username=<redacted>, "
				+ "firstName=<redacted>, lastName=<redacted>, provider=" + provider
				+ ", issuer=<redacted>, subject=<redacted>]";
	}
}
