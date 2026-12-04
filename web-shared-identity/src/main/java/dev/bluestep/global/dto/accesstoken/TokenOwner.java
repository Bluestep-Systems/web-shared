package dev.bluestep.global.dto.accesstoken;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;

import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;

/**
 * Who owns a platform token (from 6.28.0): a global user, or a user of one tenant. Never anything else.
 *
 * <p>A tenant user is keyed by the tenant and the user's key in that tenant's schema together: user seqnums are
 * unique only within a namespace database, so the tenant half is required, not decorative. A tenant user's token
 * authenticates only on that tenant's hosts.</p>
 *
 * <p>On the wire the kind is the {@code "kind"} property: {@code "global-user"} or {@code "tenant-user"}, as
 * {@code dev.bluestep.global.dto.tenant.TenantActor} spells them. An unknown kind fails binding, so an
 * authentication answer naming an owner this release cannot key authenticates nobody; a later kind arrives with a
 * contract release.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "kind")
@JsonSubTypes({
	@JsonSubTypes.Type(TokenOwner.GlobalOwner.class),
	@JsonSubTypes.Type(TokenOwner.TenantUserOwner.class)
})
public sealed interface TokenOwner permits TokenOwner.GlobalOwner, TokenOwner.TenantUserOwner {

	/**
	 * A global user's token: the kind every token minted before 6.28.0 has.
	 *
	 * @param user the account
	 */
	@JsonTypeName("global-user")
	record GlobalOwner(GlobalUserKey user) implements TokenOwner {}

	/**
	 * A tenant user's token: usable only on that tenant's hosts.
	 *
	 * @param tenant the tenant the user belongs to
	 * @param user   the user's key in that tenant's schema
	 */
	@JsonTypeName("tenant-user")
	record TenantUserOwner(TenantKey tenant, TenantUserKey user) implements TokenOwner {}
}
