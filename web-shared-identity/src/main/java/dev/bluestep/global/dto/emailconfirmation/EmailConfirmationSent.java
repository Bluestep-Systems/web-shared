package dev.bluestep.global.dto.emailconfirmation;

import java.time.Instant;
import java.util.Objects;

/**
 * A confirmation code went (6.37.0).
 *
 * @param maskedAddress where it went, masked as the self-service answers mask it ({@code j***@example.com})
 * @param expiresAt     when the code stops working
 */
public record EmailConfirmationSent(String maskedAddress, Instant expiresAt) {

	public EmailConfirmationSent {
		Objects.requireNonNull(maskedAddress, "maskedAddress");
		Objects.requireNonNull(expiresAt, "expiresAt");
	}
}
