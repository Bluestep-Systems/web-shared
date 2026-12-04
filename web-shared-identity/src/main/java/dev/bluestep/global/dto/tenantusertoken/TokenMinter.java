package dev.bluestep.global.dto.tenantusertoken;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;

/**
 * Who minted a tenant user's token (from 6.28.0), as web names them: the owner themself, an organization
 * administrator of the token's tenant, or a global administrator. Shown on the owner's own token list ("minted
 * by") and recorded with every mint.
 *
 * <p>On the wire the kind is the {@code "kind"} property: {@code "self"}, {@code "org-admin"} or
 * {@code "global-admin"}. An unknown kind fails binding; a later kind arrives with a contract release.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "kind")
@JsonSubTypes({
	@JsonSubTypes.Type(TokenMinter.Self.class),
	@JsonSubTypes.Type(TokenMinter.OrgAdmin.class),
	@JsonSubTypes.Type(TokenMinter.GlobalAdmin.class)
})
public sealed interface TokenMinter permits TokenMinter.Self, TokenMinter.OrgAdmin, TokenMinter.GlobalAdmin {

	/** The token's owner, on their own tenant's host. */
	@JsonTypeName("self")
	record Self() implements TokenMinter {}

	/**
	 * An organization administrator of the token's tenant, minting for another of its users.
	 *
	 * @param admin the administrator's key in the token's tenant's schema
	 */
	@JsonTypeName("org-admin")
	record OrgAdmin(TenantUserKey admin) implements TokenMinter {}

	/**
	 * A global administrator.
	 *
	 * @param admin the administrator's account
	 */
	@JsonTypeName("global-admin")
	record GlobalAdmin(GlobalUserKey admin) implements TokenMinter {}
}
