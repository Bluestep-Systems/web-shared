/**
 * Wire shapes for tokens owned by a tenant's own users (from 6.28.0): web-global's
 * {@code /api/v<tag>/tenant-user-tokens}, called by web (the monolith) with its service key. web decides who may
 * mint, list and revoke (the owner on their own tenant's host, an organization administrator of that tenant, a
 * global administrator) and names that person as the {@link TokenMinter}; web-global stores the token, enforces
 * the limits and records every mint and revoke.
 *
 * <ul>
 *   <li>{@code GET /tenant-user-tokens/{tenantSeqnum}/users/{userSeqnum}}: {@code 200}
 *       {@link TenantUserTokensResponse}, that user's tokens, expired ones included.</li>
 *   <li>{@code POST /tenant-user-tokens/{tenantSeqnum}/users/{userSeqnum}} with a
 *       {@link CreateTenantUserTokenRequest}: {@code 201} {@link CreatedTenantUserToken}.</li>
 *   <li>{@code GET /tenant-user-tokens/{tenantSeqnum}}: {@code 200} {@link TenantUserTokensResponse}, the tenant's
 *       inventory.</li>
 *   <li>{@code DELETE /tenant-user-tokens/{tenantSeqnum}/tokens/{id}}: {@code 204}. An optional {@link TokenMinter}
 *       body names the revoker: a person, or {@link TokenMinter.System} (from 6.29.0) for a revoke no person ran.</li>
 * </ul>
 *
 * <p>web-global holds only keys, never a tenant user's name, email or any Relate value. Its stored hash is never on
 * the wire: a token's handle is its {@code id}. A refusal is a {@link TenantUserTokenRefusal}.</p>
 *
 * <h2>From 6.31.0: web-global's routes retire</h2>
 *
 * <p>A tenant user's token now lives in its tenant's own schema, kept by web through {@code web-shared-tokens}
 * ({@code dev.bluestep.tokens}), so the four routes above are retired with web-global's tenant-user store. The shapes
 * only they used are deprecated: {@link CreateTenantUserTokenRequest} and {@link TenantUserTokensResponse}. The rest stay,
 * as web's own REST surfaces (My Account and the organization administrator's token routes) answer with them:
 * {@link TokenMinter}, {@link TenantUserTokenResponse}, {@link CreatedTenantUserToken} and
 * {@link TenantUserTokenRefusal}.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null unless annotated {@link org.jspecify.annotations.Nullable}. A record
 * component that may be absent is a {@code @Nullable} value with an {@code optX()} accessor that wraps it.</p>
 */
@NullMarked
package dev.bluestep.global.dto.tenantusertoken;

import org.jspecify.annotations.NullMarked;
