package dev.bluestep.tokens;

import java.security.SecureRandom;
import java.util.HexFormat;

/**
 * Mints raw tokens: the kind's {@linkplain TokenKind#mintPrefix() prefix}, then {@value #RANDOM_BYTES} random bytes as
 * 48 lowercase hex characters ({@code b6p_t_} or {@code b6p_g_} + 48, 54 characters). Moved from web-global's
 * {@code TokenGenerator}, which minted {@code b6pt_} for every token; nothing mints that prefix any more. Thread-safe.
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
		byte[] bytes = new byte[RANDOM_BYTES];
		random.nextBytes(bytes);
		return RawToken.minted(kind, kind.mintPrefix().text() + HEX.formatHex(bytes));
	}
}
