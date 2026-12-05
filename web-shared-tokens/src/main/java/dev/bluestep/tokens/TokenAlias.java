package dev.bluestep.tokens;

/**
 * The owner's name for a token, as stored: unique per owner. Moved from web-global's
 * {@code AccessTokenService.normalizedAlias}: trimmed ({@link String#strip}), then 1 to {@value #MAX_CODE_POINTS}
 * code points with no control character.
 *
 * @param value the alias, already in its stored form
 */
public record TokenAlias(String value) {

	/** The longest alias, in code points. */
	public static final int MAX_CODE_POINTS = 64;

	/**
	 * Holds a stored alias to the rule. {@link #of} is what turns a request's alias into one.
	 *
	 * @throws TokenRefusedException {@link TokenRefusal#ALIAS_INVALID} when it is not already in stored form
	 */
	public TokenAlias {
		if (value.isEmpty()) {
			throw new TokenRefusedException(TokenRefusal.ALIAS_INVALID, "An alias is required.");
		}
		if (!value.strip().equals(value)) {
			throw new TokenRefusedException(TokenRefusal.ALIAS_INVALID, "An alias may not start or end with spaces.");
		}
		if (value.codePointCount(0, value.length()) > MAX_CODE_POINTS) {
			throw new TokenRefusedException(TokenRefusal.ALIAS_INVALID,
					"An alias may be at most " + MAX_CODE_POINTS + " characters.");
		}
		if (value.codePoints().anyMatch(Character::isISOControl)) {
			throw new TokenRefusedException(TokenRefusal.ALIAS_INVALID, "An alias may not contain control characters.");
		}
	}

	/**
	 * A requested alias in its stored form: trimmed, then held to the rule. So {@code "laptop"} and
	 * {@code "laptop "} are one alias, whoever mints them.
	 *
	 * @param requested the alias as sent
	 * @return the alias to store
	 * @throws TokenRefusedException {@link TokenRefusal#ALIAS_INVALID} when it is blank, too long or holds a control
	 *         character
	 */
	public static TokenAlias of(String requested) {
		return new TokenAlias(requested.strip());
	}

	/** The alias itself (it is the owner's own label, not a secret). */
	@Override
	public String toString() {
		return value;
	}
}
