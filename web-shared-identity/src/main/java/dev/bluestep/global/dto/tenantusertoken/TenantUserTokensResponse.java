package dev.bluestep.global.dto.tenantusertoken;

import java.util.List;

/**
 * A user's tokens, or a tenant's inventory (from 6.28.0): the {@code 200} of the tenant-user token {@code GET}
 * routes. Newest {@code createdAt} first.
 *
 * @param tokens the tokens; empty when there are none
 * @deprecated from 6.31.0: the answer of web-global's tenant-user list routes, which are retired. Kept so a consumer
 *             still naming it compiles; to be removed in a later major.
 */
@Deprecated(since = "6.31.0")
public record TenantUserTokensResponse(List<TenantUserTokenResponse> tokens) {

	/** Jackson binds an omitted array to null whatever the null-marking says; absent means none. */
	public TenantUserTokensResponse {
		tokens = tokens == null ? List.of() : List.copyOf(tokens);
	}
}
