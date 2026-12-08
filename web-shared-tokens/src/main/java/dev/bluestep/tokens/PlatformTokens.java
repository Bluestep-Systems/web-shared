package dev.bluestep.tokens;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/**
 * The mint, revoke and lookup flows over one {@link TokenStore}. Built for one kind of owner by
 * {@link #forGlobalUsers} or {@link #forTenantUsers}, which fix the prefix a mint uses and the caps it checks. Run each
 * call inside one transaction of the caller's: the lock {@link TokenStore#lockLiveSet} takes is held until it ends,
 * and an exception rolls back everything the call wrote.
 *
 * <p><b>Mint</b>, in this order: {@link MintPolicy#check} (nothing locked or read yet), {@link TokenStore#lockLiveSet},
 * alias taken, the owner cap, the tenant cap (tenant users only), generate, hash collision, insert, the mint event.
 * <b>Revoke</b>: lock, find the owner's token, the revoke event, delete. A store adds its own checks before calling
 * (who may act for the owner; web-global's history-manager and fleet-publisher rules) and never skips these.</p>
 *
 * @param <O> the owner type of the store
 */
public final class PlatformTokens<O extends TokenOwner> {

	/**
	 * How long a token's last-accessed stamp stands before a use writes a new one: at most one write per token per
	 * window (web-global's rule since TK1).
	 */
	public static final Duration LAST_ACCESSED_REFRESH_AFTER = Duration.ofHours(12);

	private final TokenStore<O> store;
	private final TokenKind kind;
	private final TokenPrefix mintPrefix;
	private final BiConsumer<O, Instant> extraCaps;
	private final TokenGenerator generator;
	private final Clock clock;

	private PlatformTokens(TokenStore<O> store, TokenKind kind, TokenPrefix mintPrefix,
			BiConsumer<O, Instant> extraCaps, TokenGenerator generator, Clock clock) {
		this.store = store;
		this.kind = kind;
		this.mintPrefix = mintPrefix;
		this.extraCaps = extraCaps;
		this.generator = generator;
		this.clock = clock;
	}

	/**
	 * The flows over web-global's store of global users' tokens: minted {@code b6p_g_}, the owner cap only. The same as
	 * {@link #forGlobalUsers(TokenStore, TokenGenerator, Clock, TokenPrefix)} with {@link TokenPrefix#GLOBAL_USER}.
	 *
	 * @param store     the store
	 * @param generator the token source
	 * @param clock     the time a mint, revoke or use is recorded at
	 * @return the flows
	 */
	public static PlatformTokens<TokenOwner.GlobalOwner> forGlobalUsers(TokenStore<TokenOwner.GlobalOwner> store,
			TokenGenerator generator, Clock clock) {
		return forGlobalUsers(store, generator, clock, TokenPrefix.GLOBAL_USER);
	}

	/**
	 * The flows over web-global's store of global users' tokens, minting with {@code mintPrefix}: the owner cap only.
	 * From 6.36.0, so web-global can mint the legacy {@code b6pt_} again until every web deployment ring forwards
	 * {@code b6p_g_} tokens to it. Lookup is the same either way: {@link #findLive} answers a token of either prefix.
	 *
	 * @param store      the store
	 * @param generator  the token source
	 * @param clock      the time a mint, revoke or use is recorded at
	 * @param mintPrefix {@link TokenPrefix#GLOBAL_USER} or {@link TokenPrefix#LEGACY_GLOBAL_USER}
	 * @return the flows
	 * @throws IllegalArgumentException for any other prefix
	 */
	public static PlatformTokens<TokenOwner.GlobalOwner> forGlobalUsers(TokenStore<TokenOwner.GlobalOwner> store,
			TokenGenerator generator, Clock clock, TokenPrefix mintPrefix) {
		if (mintPrefix != TokenPrefix.GLOBAL_USER && mintPrefix != TokenPrefix.LEGACY_GLOBAL_USER) {
			throw new IllegalArgumentException("A global user's token is minted b6p_g_ or b6pt_, not "
					+ mintPrefix.text() + ".");
		}
		return new PlatformTokens<>(store, TokenKind.GLOBAL_USER, mintPrefix, (owner, now) -> { }, generator, clock);
	}

	/**
	 * The flows over one tenant's store of its own users' tokens: minted {@code b6p_t_}, the owner and the tenant cap.
	 * An owner of another tenant is a programming error, refused with {@link IllegalArgumentException}.
	 *
	 * @param store     the store
	 * @param generator the token source
	 * @param clock     the time a mint, revoke or use is recorded at
	 * @return the flows
	 */
	public static PlatformTokens<TokenOwner.TenantUserOwner> forTenantUsers(TenantTokenStore store,
			TokenGenerator generator, Clock clock) {
		return new PlatformTokens<>(store, TokenKind.TENANT_USER, TokenKind.TENANT_USER.mintPrefix(),
				(owner, now) -> TokenLimits.checkTenant(store, now), generator, clock);
	}

	/** The kind of token these flows mint and look up. */
	public TokenKind kind() {
		return kind;
	}

	/**
	 * The prefix these flows mint with (from 6.36.0).
	 *
	 * @return the kind's {@linkplain TokenKind#mintPrefix() own prefix}, or {@link TokenPrefix#LEGACY_GLOBAL_USER} for
	 *         global flows built to mint it
	 */
	public TokenPrefix mintPrefix() {
		return mintPrefix;
	}

	/**
	 * Mints a token.
	 *
	 * @param request the request; its owner from the caller's own authority
	 * @return the raw token (the only time it is ever returned) and the token as stored
	 * @throws TokenRefusedException naming the first rule the request breaks; nothing was written
	 */
	public MintedToken<O> mint(MintRequest<O> request) {
		O owner = request.owner();
		requireOwner(owner);
		Instant now = now();
		MintSpec spec = MintPolicy.check(kind, request, now);
		store.lockLiveSet(owner);
		if (store.aliasTaken(owner, spec.alias())) {
			throw new TokenRefusedException(TokenRefusal.ALIAS_TAKEN, "This user already has a token with that alias.");
		}
		TokenLimits.checkOwner(store, owner, now);
		extraCaps.accept(owner, now);
		RawToken raw = generator.generate(kind, mintPrefix);
		TokenHash hash = raw.hash();
		if (store.findByHash(hash).isPresent()) {
			throw new TokenRefusedException(TokenRefusal.COLLISION,
					"The generated token collided with an existing one; try again.");
		}
		NewToken<O> token = new NewToken<>(UUID.randomUUID(), owner, hash, spec.alias(), spec.scopes(),
				request.minter(), now, spec.expiresAt());
		store.insert(token);
		store.appendEvent(TokenEvent.minted(token));
		return new MintedToken<>(raw, token.issued());
	}

	/**
	 * Revokes one of {@code owner}'s tokens and records who did. A caller that knows only the id (an organization
	 * administrator's inventory) reads the owner first; the token is found again here, under the lock.
	 *
	 * @param revoker who revokes it: a person, or {@link TokenMinter.System} for a revoke no person ran
	 * @return false for an unknown id and for another owner's token alike, with nothing written
	 */
	public boolean revoke(O owner, UUID id, TokenMinter revoker) {
		requireOwner(owner);
		store.lockLiveSet(owner);
		Optional<IssuedToken<O>> found = store.findOwned(owner, id);
		found.ifPresent(token -> revokeLocked(token, revoker, now()));
		return found.isPresent();
	}

	/**
	 * Revokes every one of {@code owner}'s tokens, expired ones included, each with its own event: a user's removal,
	 * in the removal's own transaction.
	 *
	 * @param revoker who removed the user: a person, or {@link TokenMinter.System} when no person did
	 * @return how many were revoked
	 */
	public int revokeAll(O owner, TokenMinter revoker) {
		requireOwner(owner);
		store.lockLiveSet(owner);
		Instant now = now();
		List<IssuedToken<O>> tokens = store.listOwned(owner);
		tokens.forEach(token -> revokeLocked(token, revoker, now));
		return tokens.size();
	}

	/**
	 * The live token a presented one names, stamped as used at most once per {@link #LAST_ACCESSED_REFRESH_AFTER}.
	 * A token whose prefix routes to the other store is not looked up at all: there is no fallback.
	 *
	 * @param raw the presented token
	 * @return the token; empty when it routes elsewhere, is unknown, or has expired
	 */
	public Optional<IssuedToken<O>> findLive(RawToken raw) {
		if (raw.kind() != kind) {
			return Optional.empty();
		}
		Instant now = now();
		Optional<IssuedToken<O>> live = store.findByHash(raw.hash()).filter(token -> token.isLiveAt(now));
		live.filter(token -> token.optLastAccessedAt()
						.map(at -> !at.plus(LAST_ACCESSED_REFRESH_AFTER).isAfter(now))
						.orElse(true))
				.ifPresent(token -> store.touchLastAccessed(token.id(), now));
		return live;
	}

	private void revokeLocked(IssuedToken<O> token, TokenMinter revoker, Instant now) {
		store.appendEvent(TokenEvent.revoked(token, revoker, now));
		store.revoke(token.id());
	}

	/** Refuses an owner of the wrong kind, or of another tenant than a tenant store's. */
	private void requireOwner(O owner) {
		if (TokenKind.of(owner) != kind) {
			throw new IllegalArgumentException("This store keeps " + kind + " tokens only.");
		}
		if (store instanceof TenantTokenStore tenantStore && owner instanceof TokenOwner.TenantUserOwner user
				&& !tenantStore.tenant().equals(user.tenant())) {
			throw new IllegalArgumentException("This store keeps one tenant's tokens; the owner is another's.");
		}
	}

	/** Now, to the microsecond, as {@code timestamptz} keeps it, so a mint's answer is what a later list shows. */
	private Instant now() {
		return clock.instant().truncatedTo(ChronoUnit.MICROS);
	}
}
