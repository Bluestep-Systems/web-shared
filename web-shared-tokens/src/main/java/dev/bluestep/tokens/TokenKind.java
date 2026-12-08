package dev.bluestep.tokens;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.accesstoken.TokenScope;

/**
 * Whose token it is, which decides the store that keeps it, the prefix it is minted with and the scopes it may hold.
 */
public enum TokenKind {
	/**
	 * A global user's (a BlueStep account's) token, kept by web-global. Minted {@code b6p_g_}, or the legacy
	 * {@code b6pt_} by global flows built to mint it (6.36.0).
	 */
	GLOBAL_USER,
	/** A tenant's own user's (an org user's) token, kept in that tenant's schema by web. Minted {@code b6p_t_}. */
	TENANT_USER;

	/**
	 * The prefix a token of this kind is minted with by default. Never {@link TokenPrefix#LEGACY_GLOBAL_USER}: global
	 * flows mint that one only when built to with
	 * {@link PlatformTokens#forGlobalUsers(TokenStore, TokenGenerator, java.time.Clock, TokenPrefix)}.
	 *
	 * @return the minting prefix
	 */
	public TokenPrefix mintPrefix() {
		return switch (this) {
			case GLOBAL_USER -> TokenPrefix.GLOBAL_USER;
			case TENANT_USER -> TokenPrefix.TENANT_USER;
		};
	}

	/**
	 * Whether a token of this kind may hold {@code scope}: a global user's token may hold any; a tenant user's only a
	 * scope whose {@link TokenScope#audience()} is tenant-usable. The switch over the audience is exhaustive, so an
	 * audience a later release adds fails this build until someone decides what it means here.
	 *
	 * @param scope the scope
	 * @return whether it may be held
	 */
	public boolean mayHold(TokenScope scope) {
		return switch (this) {
			case GLOBAL_USER -> true;
			case TENANT_USER -> switch (scope.audience()) {
				case BOTH -> true;
				case GLOBAL_ONLY -> false;
			};
		};
	}

	/**
	 * The kind of token {@code owner} holds.
	 *
	 * @param owner the token's owner
	 * @return its kind
	 */
	public static TokenKind of(TokenOwner owner) {
		return switch (owner) {
			case TokenOwner.GlobalOwner _ -> GLOBAL_USER;
			case TokenOwner.TenantUserOwner _ -> TENANT_USER;
		};
	}
}
