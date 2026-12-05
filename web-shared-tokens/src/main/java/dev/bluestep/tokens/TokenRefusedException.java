package dev.bluestep.tokens;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * A mint refused before anything was written. Its message is a sentence for the person and names no user, tenant,
 * token or secret; {@link #scope()} names the scope the refusal is about, when there is one. No stack trace: it is an
 * answer, not a fault.
 */
public final class TokenRefusedException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	/** The longest refused value echoed back as {@link #scope()}; a longer one is not echoed. */
	static final int ECHO_MAX = 64;

	private final TokenRefusal reason;
	private final @Nullable String scope;

	/**
	 * A refusal about a scope.
	 *
	 * @param reason  why
	 * @param scope   the scope value it is about, echoed only when printable and at most {@value #ECHO_MAX}
	 *                characters; null for none
	 * @param message a sentence for the person
	 */
	public TokenRefusedException(TokenRefusal reason, @Nullable String scope, String message) {
		super(message, null, false, false);
		this.reason = Objects.requireNonNull(reason, "reason");
		this.scope = scope == null || scope.length() > ECHO_MAX || scope.codePoints().anyMatch(Character::isISOControl)
				? null
				: scope;
	}

	/**
	 * A refusal about no particular scope.
	 *
	 * @param reason  why
	 * @param message a sentence for the person
	 */
	public TokenRefusedException(TokenRefusal reason, String message) {
		this(reason, null, message);
	}

	/** Why the mint was refused. */
	public TokenRefusal reason() {
		return reason;
	}

	/** The scope value the refusal is about; empty when none, or when the value was not fit to echo. */
	public Optional<String> scope() {
		return Optional.ofNullable(scope);
	}

	/** {@link #getMessage()}, never null. */
	@Override
	public String getMessage() {
		String message = super.getMessage();
		return message == null ? "" : message;
	}
}
