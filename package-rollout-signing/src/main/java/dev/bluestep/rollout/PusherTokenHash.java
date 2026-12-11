package dev.bluestep.rollout;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * The hash of the token a pusher pushed with: the SHA-512 hex web-global stores a global token under, the form the
 * gateway already sends to {@code token-check} (the raw token never leaves the gateway). Carried in the signed claims
 * so web-global can re-check, on every rollout call, that the very token the push came with is still live, still the
 * pusher's, and still holds {@code registry:push}.
 *
 * <p>A credential's stand-in: never logged, and {@link #toString()} does not render it.</p>
 *
 * @param value 128 lowercase hex digits
 */
public record PusherTokenHash(String value) {

	/** What a hash is: SHA-512 in lowercase hex. */
	public static final String PATTERN = "^[0-9a-f]{128}$";

	private static final Pattern COMPILED = Pattern.compile(PATTERN);

	/** Requires the pattern. */
	public PusherTokenHash {
		Objects.requireNonNull(value, "value");
		if (!COMPILED.matcher(value).matches()) {
			throw new IllegalArgumentException("not a token hash");
		}
	}

	/** Redacted: a token hash is never rendered. */
	@Override
	public String toString() {
		return "PusherTokenHash[redacted]";
	}
}
