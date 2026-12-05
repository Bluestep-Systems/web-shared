package dev.bluestep.global.dto.tenantusertoken;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;

/**
 * Who minted or revoked a tenant user's token (from 6.28.0), as web names them: the owner themself, an organization
 * administrator of the token's tenant, a global administrator, or (from 6.29.0, revoking only) the platform itself.
 * Shown on the owner's own token list ("minted by") and recorded with every mint and revoke.
 *
 * <p>On the wire the kind is the {@code "kind"} property: {@code "self"}, {@code "org-admin"},
 * {@code "global-admin"} or {@code "system"}. An unknown kind fails binding; a later kind arrives with a contract
 * release.</p>
 *
 * <p>A minter is always a person: {@link System} is never one ({@link CreateTenantUserTokenRequest#isMinterAPerson()}),
 * so a listed token's {@code minter} is never {@code system}. A revoker may be any kind.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "kind")
@JsonSubTypes({
	@JsonSubTypes.Type(TokenMinter.Self.class),
	@JsonSubTypes.Type(TokenMinter.OrgAdmin.class),
	@JsonSubTypes.Type(TokenMinter.GlobalAdmin.class),
	@JsonSubTypes.Type(TokenMinter.System.class)
})
public sealed interface TokenMinter
		permits TokenMinter.Self, TokenMinter.OrgAdmin, TokenMinter.GlobalAdmin, TokenMinter.System {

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

	/**
	 * A platform process acting with no person behind it (from 6.29.0); valid only as a revoker, never as a minter.
	 * web names it when a user removal that no person ran revokes the removed user's tokens.
	 */
	@JsonTypeName("system")
	record System() implements TokenMinter {}
}
