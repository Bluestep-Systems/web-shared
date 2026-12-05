package dev.bluestep.tokens;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import dev.bluestep.global.dto.accesstoken.TokenOwner;

/**
 * What a platform-token store implements (the SPI): web-global's for global users'
 * ({@code TokenStore<TokenOwner.GlobalOwner>}), web's for one tenant's own users ({@link TenantTokenStore}).
 * {@link PlatformTokens} runs the flows over it; a store's callers go through those flows to mint and revoke, so both
 * stores refuse the same things for the same reasons.
 *
 * <p>Every method runs inside the caller's transaction. The owner type keeps each store's keys its own: a global store
 * is never handed a tenant user, nor the reverse.</p>
 *
 * @param <O> the owner type this store keys tokens by
 */
public interface TokenStore<O extends TokenOwner> {

	/**
	 * Locks the live set every cap on a mint for {@code owner} counts, until the transaction ends, so that two mints
	 * cannot both pass a count: the owner's tokens for a global store; <b>the whole tenant's</b> for a
	 * {@link TenantTokenStore}, whose tenant cap counts every owner. Re-entrant within a transaction. Taken before any
	 * token row lock, never after.
	 *
	 * @param owner the owner about to be minted for, or whose token is about to be revoked
	 */
	void lockLiveSet(O owner);

	/**
	 * How many of {@code owner}'s tokens are live at {@code now} (unexpired).
	 *
	 * @return the count
	 */
	int countLiveOwnedBy(O owner, Instant now);

	/**
	 * Whether {@code owner} already has a token with {@code alias}, expired ones included.
	 *
	 * @return whether it is taken
	 */
	boolean aliasTaken(O owner, TokenAlias alias);

	/**
	 * Stores a new token.
	 *
	 * @param token the token; its hash and its (owner, alias) are unique, which the flow has checked under the lock
	 */
	void insert(NewToken<O> token);

	/**
	 * Revokes a token: deletes its row. The flow has already found it with {@link #findOwned} under the lock and
	 * recorded the event.
	 *
	 * @param id the token's id
	 */
	void revoke(UUID id);

	/**
	 * The token stored under {@code hash}, expired or not. Whether its owner may still use it (active, not removed) is
	 * the store's own check, outside this interface.
	 *
	 * @return the token; empty when no token has this hash
	 */
	Optional<IssuedToken<O>> findByHash(TokenHash hash);

	/**
	 * One of {@code owner}'s tokens by id.
	 *
	 * @return the token; empty for an unknown id and for another owner's token alike
	 */
	Optional<IssuedToken<O>> findOwned(O owner, UUID id);

	/**
	 * Every one of {@code owner}'s tokens, expired ones included, newest first.
	 *
	 * @return the tokens; empty when there are none
	 */
	List<IssuedToken<O>> listOwned(O owner);

	/**
	 * Stamps a token as used at {@code at}. {@link PlatformTokens#findLive} calls it at most once per
	 * {@link PlatformTokens#LAST_ACCESSED_REFRESH_AFTER}.
	 *
	 * @param id the token's id
	 */
	void touchLastAccessed(UUID id, Instant at);

	/**
	 * Records a mint or revoke, insert-only, in the same transaction as the change.
	 *
	 * @param event the event
	 */
	void appendEvent(TokenEvent event);
}
