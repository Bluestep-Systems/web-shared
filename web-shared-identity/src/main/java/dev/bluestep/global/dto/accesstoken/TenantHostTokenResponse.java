package dev.bluestep.global.dto.accesstoken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

/**
 * A live token, as web-global's tenant-host lookup answers it (from 6.28.0):
 * {@code GET /api/v<tag>/tenant-host-tokens/{tenantSeqnum}} with the token's hash in the header, {@code 200}. A
 * token that is not live, not usable on a tenant host, or a tenant user's token of another tenant is a plain
 * {@code 404}, the same for all, and is not stamped as used.
 *
 * <p>Only a web that enforces scopes calls this lookup; one that does not keeps calling {@code /by-token}, which
 * answers only tokens holding {@code mcp}. So a confined token never reaches a web that would read it as full
 * access.</p>
 *
 * <p>The caller still checks the answer: a {@link TokenOwner.TenantUserOwner}'s tenant must be the host's, and the
 * user it keys must be a tenant user, not a global one; a {@link TokenOwner.GlobalOwner} must key a global
 * user.</p>
 *
 * @param owner     whose token it is
 * @param id        the token's stable id: its handle in logs and audit, never its hash
 * @param alias     the owner's name for it
 * @param scopes    the EFFECTIVE scopes (web-global's legacy rule applied), each a {@link TokenScope#wire()}
 *                  spelling, sorted, no duplicates. Strings, as in {@link TokenCheckResponse}, so a reader older than
 *                  the app ignores a scope it does not know rather than failing to bind the answer;
 *                  {@link #knownScopes()} reads them
 * @param expiresAt when it stops working; absent when it never does
 * @deprecated from 6.31.0: only web-global's tenant-host lookup answered this, and it is retired (design revision 3:
 *             a tenant user's token lives in its tenant's schema and is looked up there; a global user's through
 *             {@code /by-token}). Kept so a consumer still naming it compiles; to be removed in a later major.
 */
@Deprecated(since = "6.31.0")
public record TenantHostTokenResponse(TokenOwner owner, UUID id, String alias, List<String> scopes,
		@Nullable Instant expiresAt) {

	/** Jackson binds an omitted array to null whatever the null-marking says; absent means no scopes. */
	public TenantHostTokenResponse {
		scopes = scopes == null ? List.of() : List.copyOf(scopes);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty when the token never expires. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/**
	 * {@link #scopes} this release knows, by {@link TokenScope#knownOf}: a spelling from a newer release grants
	 * nothing. Not a wire property.
	 *
	 * @return the known scopes; unmodifiable
	 */
	public Set<TokenScope> knownScopes() {
		return TokenScope.knownOf(scopes);
	}
}
