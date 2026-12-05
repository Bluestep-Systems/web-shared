package dev.bluestep.tokens;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.accesstoken.TokenScope;

/**
 * A stored token, as a {@link TokenStore} reads it back. Never its hash or secret.
 *
 * @param id             its stable id
 * @param owner          whose it is
 * @param alias          the owner's name for it
 * @param scopes         its EFFECTIVE scopes: a store whose older rows predate scopes applies its own legacy rule
 *                       when it builds this (web-global reads an empty or free-text set as {@code mcp}); a value this
 *                       release does not know is left out
 * @param createdAt      when it was minted
 * @param expiresAt      when it stops working, possibly past; null for never
 * @param lastAccessedAt when it last authenticated, to within {@link PlatformTokens#LAST_ACCESSED_REFRESH_AFTER};
 *                       null if never
 * @param <O>            the owner's type
 */
public record IssuedToken<O extends TokenOwner>(UUID id, O owner, TokenAlias alias, List<TokenScope> scopes,
		Instant createdAt, @Nullable Instant expiresAt, @Nullable Instant lastAccessedAt) {

	/** Copies {@code scopes}. */
	public IssuedToken {
		scopes = List.copyOf(scopes);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty for never. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/** {@link #lastAccessedAt}, as an {@code Optional}: empty if never used. */
	public Optional<Instant> optLastAccessedAt() {
		return Optional.ofNullable(lastAccessedAt);
	}

	/**
	 * Whether it still works at {@code now}: it never expires, or expires after {@code now}. The owner's own state
	 * (active, not removed) is the store's to check.
	 *
	 * @param now the moment
	 * @return whether it is live
	 */
	public boolean isLiveAt(Instant now) {
		return expiresAt == null || expiresAt.isAfter(now);
	}
}
