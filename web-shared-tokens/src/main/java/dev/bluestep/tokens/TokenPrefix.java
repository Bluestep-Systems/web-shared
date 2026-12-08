package dev.bluestep.tokens;

import java.util.Optional;

/**
 * The prefixes a presented bearer token may start with, and the store each routes to. A caller tells from the raw
 * token alone which store to ask, and asks only that one: no fallback, so a token is looked up in exactly one place.
 *
 * <p>No prefix is a prefix of another ({@code b6pt_} and {@code b6p_t_} differ at the fourth character), so a token
 * matches at most one; {@link #of} still takes the longest match, so a later prefix cannot change that silently. The
 * hash ({@link TokenHash}) is of the whole raw token, prefix included, so the prefix changes nothing a store keeps.</p>
 */
public enum TokenPrefix {
	/** A tenant user's token: routes to the tenant's own store. Minted from 6.31.0. */
	TENANT_USER("b6p_t_"),
	/** A global user's token: routes to web-global. Minted from 6.31.0. */
	GLOBAL_USER("b6p_g_"),
	/**
	 * A global user's token as web-global minted it before 6.31.0, and mints it again from 6.36.0 while any web
	 * deployment ring forwards only {@code b6pt_} tokens to it: routes to web-global exactly as {@link #GLOBAL_USER}
	 * does. No longer deprecated from 6.36.0, since new tokens bear it.
	 */
	LEGACY_GLOBAL_USER("b6pt_"),
	/** Reserved for OAuth tokens: routes to no platform-token store, so a token bearing it is treated as unknown. Never
	 *  minted here. */
	OAUTH_RESERVED("b6p_o_");

	private final String text;

	TokenPrefix(String text) {
		this.text = text;
	}

	/**
	 * The prefix as it starts a raw token.
	 *
	 * @return e.g. {@code b6p_t_}
	 */
	public String text() {
		return text;
	}

	/**
	 * The store a token with this prefix belongs to.
	 *
	 * @return the kind; empty for {@link #OAUTH_RESERVED}, which no platform-token store answers
	 */
	public Optional<TokenKind> route() {
		return switch (this) {
			case TENANT_USER -> Optional.of(TokenKind.TENANT_USER);
			case GLOBAL_USER, LEGACY_GLOBAL_USER -> Optional.of(TokenKind.GLOBAL_USER);
			case OAUTH_RESERVED -> Optional.empty();
		};
	}

	/**
	 * The prefix {@code presented} starts with (case-sensitive), the longest when more than one would match.
	 *
	 * @param presented a bearer token as presented
	 * @return its prefix; empty for a value that starts with none, which is no platform token
	 */
	public static Optional<TokenPrefix> of(String presented) {
		TokenPrefix found = null;
		for (TokenPrefix prefix : values()) {
			if (presented.startsWith(prefix.text) && (found == null || prefix.text.length() > found.text.length())) {
				found = prefix;
			}
		}
		return Optional.ofNullable(found);
	}
}
