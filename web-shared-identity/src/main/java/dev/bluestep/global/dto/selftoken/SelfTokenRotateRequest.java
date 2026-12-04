package dev.bluestep.global.dto.selftoken;

import java.time.Instant;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * A rotation's optional body (6.24.0, CU-1k5g91btqvr): {@code POST /self-tokens/{id}/rotations} and
 * {@code POST /my-account/access-tokens/{id}/rotations}. No body, or no {@link #expiresAt}, keeps the token's expiry,
 * as every rotation did before 6.24.0.
 *
 * <p>Shape only; the rules are web-global's, answered as a {@link SelfTokenRefusal}: an {@link #expiresAt} for a token
 * that is not refreshable is {@code NOT_REFRESHABLE}; one not in the future is {@code INVALID_REQUEST}; one more than
 * 365 days away (with a few minutes' grace for a caller's clock) is {@code EXPIRY_TOO_FAR}. An expired token is
 * {@code TOKEN_EXPIRED} whatever the body says. A retry under the same {@code Idempotency-Key} answers the first
 * rotation whatever its body.</p>
 *
 * @param expiresAt the replacement's new expiry; absent to keep the old token's
 */
public record SelfTokenRotateRequest(@Nullable Instant expiresAt) {

	/**
	 * Gateway to web-global only (6.24.0): {@code true} asks for an {@code Idempotency-Key} replay and nothing else. A
	 * rotation this key already made for this token is answered again; anything else is refused
	 * {@code INVALID_REQUEST} and nothing rotates. The gateway sends it, bodiless, when a keyed retry's body does not
	 * parse, so the retry still recovers its secret.
	 */
	public static final String REPLAY_ONLY_HEADER = "B6P-Replay-Only";

	/** No new lifetime: the replacement keeps the old token's expiry. */
	public static final SelfTokenRotateRequest KEEP_EXPIRY = new SelfTokenRotateRequest(null);

	/** {@link #expiresAt}, as an {@code Optional}. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}
}
