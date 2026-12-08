package dev.bluestep.tokens;

import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Mints raw tokens: a prefix, then {@value #RANDOM_BYTES} random bytes as 48 lowercase hex characters ({@code b6p_t_}
 * or {@code b6p_g_} + 48, 54 characters). Moved from web-global's {@code TokenGenerator}, which minted {@code b6pt_} +
 * the same 48 for every token (53 characters). From 6.36.0 global flows built with
 * {@link PlatformTokens#forGlobalUsers(TokenStore, TokenGenerator, java.time.Clock, TokenPrefix)} mint that legacy
 * shape again, until every web deployment ring forwards {@code b6p_g_} tokens. Thread-safe.
 */
public final class TokenGenerator {

	/** Random bytes per token: 192 bits. */
	public static final int RANDOM_BYTES = 24;

	private static final HexFormat HEX = HexFormat.of();

	private final SecureRandom random;

	/** A generator over a new {@link SecureRandom}. */
	public TokenGenerator() {
		this(new SecureRandom());
	}

	/**
	 * A generator over {@code random}.
	 *
	 * @param random the source of every token's bytes
	 */
	public TokenGenerator(SecureRandom random) {
		this.random = random;
	}

	/**
	 * A new raw token for an owner of {@code kind}.
	 *
	 * @param kind whose token it is
	 * @return the token
	 */
	public RawToken generate(TokenKind kind) {
		return generate(kind, kind.mintPrefix());
	}

	/**
	 * A new raw token for an owner of {@code kind}, minted with {@code prefix}.
	 *
	 * @param kind   whose token it is
	 * @param prefix a prefix that {@linkplain TokenPrefix#route() routes} to {@code kind}
	 * @return the token
	 * @throws IllegalArgumentException for a prefix that routes elsewhere or nowhere
	 */
	RawToken generate(TokenKind kind, TokenPrefix prefix) {
		if (prefix.route().filter(kind::equals).isEmpty()) {
			throw new IllegalArgumentException(prefix.text() + " does not route to " + kind + ".");
		}
		byte[] bytes = new byte[RANDOM_BYTES];
		random.nextBytes(bytes);
		return RawToken.minted(prefix, kind, prefix.text() + HEX.formatHex(bytes));
	}
}
