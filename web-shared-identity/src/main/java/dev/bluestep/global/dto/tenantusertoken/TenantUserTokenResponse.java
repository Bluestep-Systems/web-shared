package dev.bluestep.global.dto.tenantusertoken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;

/**
 * One tenant user's token (from 6.28.0), as the tenant-user token routes list it. The secret and its hash are never
 * part of it.
 *
 * @param id         the token's stable id, what {@code DELETE} addresses
 * @param tenant     the owner's tenant
 * @param user       the owner's key in that tenant's schema
 * @param alias      the owner's name for it, unique per owner
 * @param scopes     the scopes it holds, each a {@code TokenScope} wire spelling, sorted. Strings, as in
 *                   {@code TokenCheckResponse}, so a reader older than the app ignores a scope it does not know
 * @param minter     who minted it
 * @param createdAt  when it was minted
 * @param expiresAt  when it stops working, possibly in the past (expired tokens are listed so they can be revoked);
 *                   absent when it never expires
 * @param lastUsedAt when it last authenticated, approximately; absent if never
 */
public record TenantUserTokenResponse(UUID id, TenantKey tenant, TenantUserKey user, String alias,
		List<String> scopes, TokenMinter minter, Instant createdAt, @Nullable Instant expiresAt,
		@Nullable Instant lastUsedAt) {

	/** Jackson binds an omitted array to null whatever the null-marking says; absent means no scopes. */
	public TenantUserTokenResponse {
		scopes = scopes == null ? List.of() : List.copyOf(scopes);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty when the token never expires. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/** {@link #lastUsedAt}, as an {@code Optional}: empty when it was never used. */
	public Optional<Instant> optLastUsedAt() {
		return Optional.ofNullable(lastUsedAt);
	}
}
