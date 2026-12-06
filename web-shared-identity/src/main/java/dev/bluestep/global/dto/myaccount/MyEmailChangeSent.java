package dev.bluestep.global.dto.myaccount;

import java.time.Instant;
import java.util.Objects;

/**
 * The answer of {@code POST /my-account/email-change} (6.33.0): a code is on its way to the new address.
 *
 * @param maskedAddress the new address as a person may see it ({@code n***@example.com})
 * @param expiresAt     when the code stops working
 */
public record MyEmailChangeSent(String maskedAddress, Instant expiresAt) {

	public MyEmailChangeSent {
		Objects.requireNonNull(maskedAddress, "maskedAddress");
		Objects.requireNonNull(expiresAt, "expiresAt");
	}
}
