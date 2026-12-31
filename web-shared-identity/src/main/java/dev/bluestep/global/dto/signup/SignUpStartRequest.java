package dev.bluestep.global.dto.signup;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /sign-ups/requests} (6.56.0): mail a sign-up code to {@code email}, or "you already have an account" when
 * an enabled account holds it confirmed. {@code 202} {@link SignUpStarted} either way (see the package); a string that
 * is not one plain address is {@link SignUpRefusal.Reason#EMAIL_INVALID}. {@link #toString()} leaves the address and the
 * mark out.
 *
 * @param email the address the person wants the account under; trimmed, case ignored
 * @param browserMark (6.65.0, CU-1k5g91bw0h3) the mark the gateway gave the browser that asks, at most
 *                    {@value #MAX_BROWSER_MARK} characters: a code belongs to the address and the browser it was asked
 *                    from. Null, and then off the wire, from a gateway before 6.65.0 or a browser with no mark
 */
public record SignUpStartRequest(@NotNull @Size(max = MAX_EMAIL) String email,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable @Size(max = MAX_BROWSER_MARK) String browserMark) {

	/** The longest address read at all. */
	public static final int MAX_EMAIL = 254;

	/** The longest browser mark read at all. */
	public static final int MAX_BROWSER_MARK = 64;

	public SignUpStartRequest {
		Objects.requireNonNull(email, "email");
	}

	/**
	 * A request with no browser mark, as before 6.65.0. For callers only: without the annotation a one-string
	 * constructor would also bind a bare JSON string.
	 */
	@JsonCreator(mode = JsonCreator.Mode.DISABLED)
	public SignUpStartRequest(String email) {
		this(email, null);
	}

	/** The browser's mark, when the request carries one. */
	public Optional<String> optBrowserMark() {
		return Optional.ofNullable(browserMark);
	}

	/** Never the address nor the mark. */
	@Override
	public String toString() {
		return "SignUpStartRequest[email=<redacted>, browserMark=<redacted>]";
	}
}
