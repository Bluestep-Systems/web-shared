package dev.bluestep.rollout;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

/**
 * The random part of a {@link SystemReadClaims} (1.1.1, ruling R-179): 128 bits from {@link SecureRandom}, in unpadded
 * base64url (22 characters). A system read claim names no person and no pod, so without it two claims for the same
 * package issued in the same second (two gateway pods, one each side of a lease handover) would be the same bytes, the
 * same MAC, and web-global, which takes each signature once, would refuse the second as already used. With it, no two
 * claims are alike.
 *
 * <p>Held to one spelling: exactly 22 base64url characters that decode to 16 bytes and encode back to themselves, so the
 * final character's two unused bits are zero and one nonce has exactly one encoding. Not a secret: it rides in the
 * signed claims in the clear.</p>
 *
 * @param value the 22-character unpadded base64url form of 16 random bytes
 */
public record SystemReadNonce(String value) {

	/** How many random bytes a nonce holds. */
	public static final int BYTES = 16;

	/** Its length in unpadded base64url. */
	public static final int LENGTH = 22;

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
	private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

	/** Requires the one canonical spelling of 16 bytes. */
	public SystemReadNonce {
		Objects.requireNonNull(value, "value");
		if (value.length() != LENGTH || !value.matches("^[A-Za-z0-9_-]+$")) {
			throw new IllegalArgumentException("a nonce is 22 base64url characters");
		}
		byte[] bytes = DECODER.decode(value);
		if (bytes.length != BYTES || !ENCODER.encodeToString(bytes).equals(value)) {
			throw new IllegalArgumentException("a nonce is the one spelling of 16 bytes");
		}
	}

	/**
	 * A fresh nonce, from {@link SecureRandom}.
	 *
	 * @return 128 new random bits
	 */
	public static SystemReadNonce random() {
		byte[] bytes = new byte[BYTES];
		RANDOM.nextBytes(bytes);
		return new SystemReadNonce(ENCODER.encodeToString(bytes));
	}
}
