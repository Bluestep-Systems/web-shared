package dev.bluestep.tokens;

import java.time.Instant;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.tenant.TenantKey;

/**
 * The store of one tenant's own users' tokens (web's {@code platform_token}, in the tenant's schema). Every owner it
 * is handed is a user of {@link #tenant()}; its {@link #lockLiveSet} covers the whole tenant, because the tenant cap
 * counts every owner.
 */
public interface TenantTokenStore extends TokenStore<TokenOwner.TenantUserOwner> {

	/**
	 * The tenant whose tokens this store keeps.
	 *
	 * @return the tenant
	 */
	TenantKey tenant();

	/**
	 * How many of the tenant's tokens are live at {@code now} (unexpired), every owner's together.
	 *
	 * @return the count
	 */
	int countLiveInTenant(Instant now);
}
