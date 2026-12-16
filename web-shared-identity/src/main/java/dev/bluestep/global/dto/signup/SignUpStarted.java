package dev.bluestep.global.dto.signup;

import java.time.Instant;
import java.util.Objects;

/**
 * The answer of {@code POST /sign-ups/requests} (6.56.0). It is the same for every address, so it says nothing of
 * whether a code was mailed.
 *
 * @param expiresAt when a code mailed now stops working
 */
public record SignUpStarted(Instant expiresAt) {

	public SignUpStarted {
		Objects.requireNonNull(expiresAt, "expiresAt");
	}
}
