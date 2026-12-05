package dev.bluestep.tokens;

import java.util.regex.Pattern;

import dev.bluestep.global.dto.accesstoken.TokenHasher;

/**
 * What a store keeps of a token and looks it up by: the lowercase hex SHA-512 of the whole raw token, prefix included.
 * Computed by {@link TokenHasher#sha512Hex}, the definition web-global has stored since tokens began, so a legacy
 * {@code b6pt_} token's stored hash still matches. A slow KDF is unnecessary: a minted token carries 192 random bits.
 *
 * @param hex 128 lowercase hex characters
 */
public record TokenHash(String hex) {

	private static final Pattern SHAPE = Pattern.compile("[0-9a-f]{128}");

	/** Refuses anything but 128 lowercase hex characters, so a raw token can never be passed where a hash belongs. */
	public TokenHash {
		if (!SHAPE.matcher(hex).matches()) {
			throw new IllegalArgumentException("A token hash is 128 lowercase hex characters.");
		}
	}

	/**
	 * The hash of a raw token.
	 *
	 * @param raw the token
	 * @return its hash
	 */
	public static TokenHash of(RawToken raw) {
		return new TokenHash(TokenHasher.sha512Hex(raw.reveal()));
	}
}
