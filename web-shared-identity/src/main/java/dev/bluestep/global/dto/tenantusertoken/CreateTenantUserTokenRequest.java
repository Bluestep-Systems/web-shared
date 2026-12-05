package dev.bluestep.global.dto.tenantusertoken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * Minting a token for a tenant user (from 6.28.0): the body of
 * {@code POST /tenant-user-tokens/{tenantSeqnum}/users/{userSeqnum}}.
 *
 * <p>Shape only; the rules are web-global's and answer a {@link TenantUserTokenRefusal}: {@link #tenant} and
 * {@link #user} must be the path's; the alias is trimmed and must be 1-64 characters with no control characters,
 * unique among the user's tokens; the scopes must be non-empty {@code TokenScope} spellings, each of
 * {@code TokenAudience.BOTH}; at most 50 live tokens per user and 500 per tenant. web, not web-global, has checked
 * that the user exists, is active, is not a global user, and that the minter may mint for them. A
 * {@link TokenMinter.System} minter fails Bean Validation (from 6.29.0, {@link #isMinterAPerson()}).</p>
 *
 * @param tenant    the owner's tenant
 * @param user      the owner's key in that tenant's schema
 * @param alias     the owner's name for the token
 * @param scopes    the scopes it is to hold, {@code TokenScope} wire spellings
 * @param expiresAt when it stops working; absent for never
 * @param minter    who is minting it: a person, never {@link TokenMinter.System}
 * @deprecated from 6.31.0: the body of web-global's tenant-user mint, which is retired; web mints a tenant user's
 *             token in its own store through {@code dev.bluestep.tokens.PlatformTokens}. Kept so a consumer still
 *             naming it compiles; to be removed in a later major.
 */
@Deprecated(since = "6.31.0")
public record CreateTenantUserTokenRequest(@NotNull TenantKey tenant, @NotNull TenantUserKey user, String alias,
		List<String> scopes, @Nullable Instant expiresAt, @NotNull TokenMinter minter) {

	/** Jackson binds an omitted string or array to null whatever the null-marking says: absent means empty. */
	public CreateTenantUserTokenRequest {
		alias = alias == null ? "" : alias;
		scopes = scopes == null ? List.of() : List.copyOf(scopes);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty for a token that never expires. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/**
	 * Bean Validation's half of "a minter is a person" (from 6.29.0): {@link TokenMinter.System} names a platform
	 * process, which may revoke a token but never mint one. {@code true} for an absent minter, which
	 * {@code @NotNull} reports.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the minter, when present, is not {@link TokenMinter.System}
	 */
	@JsonIgnore
	@AssertTrue(message = "minter must be a person, never system")
	public boolean isMinterAPerson() {
		return !(minter instanceof TokenMinter.System);
	}
}
