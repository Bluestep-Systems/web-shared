package dev.bluestep.global.dto.accesstoken;

/**
 * Whose tokens may hold a {@link TokenScope} (from 6.28.0). A scope's audience is fixed by the scope; web-global's
 * mint refuses a {@link #GLOBAL_ONLY} scope on a token owned by a tenant's own user.
 */
public enum TokenAudience {
	/** Only a global user's token: the gateway's surfaces (registry, self-service tokens, knowledge-base
	 *  administration and history rewrites). */
	GLOBAL_ONLY,
	/** A global user's token or a tenant user's: the scopes honoured at tenant hosts. */
	BOTH;

	/** Whether a token owned by a tenant's own user may hold a scope of this audience. */
	public boolean tenantUsable() {
		return this == BOTH;
	}
}
