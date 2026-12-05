package dev.bluestep.tokens;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.accesstoken.TokenScope;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/**
 * A token {@link PlatformTokens#mint} hands to {@link TokenStore#insert}: everything a row holds. The raw secret is not
 * part of it.
 *
 * @param id        its stable id, the handle in logs, audit and revoke; never the hash
 * @param owner     whose it is
 * @param hash      what it is looked up by
 * @param alias     the owner's name for it
 * @param scopes    its scopes, at least one, deduplicated and sorted by spelling
 * @param minter    who minted it: a person, never {@link TokenMinter.System}
 * @param createdAt when, to the microsecond
 * @param expiresAt when it stops working; null for never
 * @param <O>       the owner's type
 */
public record NewToken<O extends TokenOwner>(UUID id, O owner, TokenHash hash, TokenAlias alias,
		List<TokenScope> scopes, TokenMinter minter, Instant createdAt, @Nullable Instant expiresAt) {

	/** Copies {@code scopes}. */
	public NewToken {
		scopes = List.copyOf(scopes);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty for never. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/**
	 * The token as a store lists it right after the insert: never used.
	 *
	 * @return the issued token
	 */
	public IssuedToken<O> issued() {
		return new IssuedToken<>(id, owner, alias, scopes, createdAt, expiresAt, null);
	}
}
