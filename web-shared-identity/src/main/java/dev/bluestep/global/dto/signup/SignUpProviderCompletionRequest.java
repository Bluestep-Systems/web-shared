package dev.bluestep.global.dto.signup;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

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
 * @param browserMark (6.65.0, CU-1k5g91bw0h3) the mark the gateway gave the browser that asks, at most
 *                    {@value SignUpStartRequest#MAX_BROWSER_MARK} characters: a code belongs to the address and the browser it was asked
 *                    from. Null, and then off the wire, from a gateway before 6.65.0 or a browser with no mark
 */
public record SignUpProviderCompletionRequest(@NotNull @Size(max = SignUpStartRequest.MAX_EMAIL) String email,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_CODE) String code,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_FIELD) String username,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_FIELD) String firstName,
		@NotNull @Size(max = SignUpCompletionRequest.MAX_FIELD) String lastName,
		@NotBlank @Size(max = MAX_PROVIDER) String provider, @NotBlank @Size(max = MAX_IDENTITY) String issuer,
		@NotBlank @Size(max = MAX_IDENTITY) String subject,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable @Size(max = SignUpStartRequest.MAX_BROWSER_MARK) String browserMark) {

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

	/** A request with no browser mark, as before 6.65.0. */
	public SignUpProviderCompletionRequest(String email, String code, String username, String firstName,
			String lastName, String provider, String issuer, String subject) {
		this(email, code, username, firstName, lastName, provider, issuer, subject, null);
	}

	/** The browser's mark, when the request carries one. */
	public Optional<String> optBrowserMark() {
		return Optional.ofNullable(browserMark);
	}

	/** Never the address, the code, the issuer, the subject or the mark, nor who the person is. */
	@Override
	public String toString() {
		return "SignUpProviderCompletionRequest[email=<redacted>, code=<redacted>, username=<redacted>, "
				+ "firstName=<redacted>, lastName=<redacted>, provider=" + provider
				+ ", issuer=<redacted>, subject=<redacted>, browserMark=<redacted>]";
	}
}
