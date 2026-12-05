package dev.bluestep.tokens;

import java.time.Instant;

import dev.bluestep.global.dto.accesstoken.TokenOwner;

/**
 * The live-token caps, and their check against a {@link TokenStore}. Live means not expired; expired tokens count
 * toward neither cap. Both checks belong under {@link TokenStore#lockLiveSet}, so two replicas cannot both pass.
 */
public final class TokenLimits {

	/** Live tokens one owner may hold, of either kind (web-global's cap since ruling 2026-11-10 "TK1 Q4"). */
	public static final int OWNER_LIVE_LIMIT = 50;

	/** Live tenant-user tokens one tenant may hold. Global users' tokens belong to no tenant and are not counted. */
	public static final int TENANT_LIVE_LIMIT = 500;

	private TokenLimits() {
	}

	/**
	 * Refuses a mint for an owner already at {@link #OWNER_LIVE_LIMIT}.
	 *
	 * @throws TokenRefusedException {@link TokenRefusal#OWNER_LIMIT}
	 */
	public static <O extends TokenOwner> void checkOwner(TokenStore<O> store, O owner, Instant now) {
		if (store.countLiveOwnedBy(owner, now) >= OWNER_LIVE_LIMIT) {
			throw new TokenRefusedException(TokenRefusal.OWNER_LIMIT, "This user already holds " + OWNER_LIVE_LIMIT
					+ " live tokens; revoke one before minting another.");
		}
	}

	/**
	 * Refuses a mint in a tenant already at {@link #TENANT_LIVE_LIMIT}.
	 *
	 * @throws TokenRefusedException {@link TokenRefusal#TENANT_LIMIT}
	 */
	public static void checkTenant(TenantTokenStore store, Instant now) {
		if (store.countLiveInTenant(now) >= TENANT_LIVE_LIMIT) {
			throw new TokenRefusedException(TokenRefusal.TENANT_LIMIT, "This organization already holds "
					+ TENANT_LIVE_LIMIT + " live tokens; revoke one before minting another.");
		}
	}
}
