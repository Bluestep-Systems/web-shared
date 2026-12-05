package dev.bluestep.tokens;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/**
 * A mint as the caller asks for it, before {@link MintPolicy} has looked at it. The owner always comes from the
 * caller's own authority (the session, or a target the caller may act for), never from a request body.
 *
 * @param owner     whose token it is to be
 * @param alias     the owner's name for it, as sent
 * @param scopes    the scopes as sent: {@code TokenScope} wire spellings, in any order; a JSON array may carry nulls
 * @param expiresAt when it is to stop working; null for never
 * @param minter    who is minting it
 * @param <O>       the owner's type, which fixes the store
 */
public record MintRequest<O extends TokenOwner>(O owner, String alias, List<@Nullable String> scopes,
		@Nullable Instant expiresAt, TokenMinter minter) {

	/** Copies {@code scopes}, nulls kept for the policy to refuse. */
	public MintRequest {
		scopes = Collections.unmodifiableList(new ArrayList<>(scopes));
	}

	/**
	 * A request from any collection of scope spellings.
	 *
	 * @return the request
	 */
	public static <O extends TokenOwner> MintRequest<O> of(O owner, String alias,
			Collection<? extends @Nullable String> scopes, Optional<Instant> expiresAt, TokenMinter minter) {
		return new MintRequest<>(owner, alias, new ArrayList<@Nullable String>(scopes), expiresAt.orElse(null), minter);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty for a token that never expires. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}
}
