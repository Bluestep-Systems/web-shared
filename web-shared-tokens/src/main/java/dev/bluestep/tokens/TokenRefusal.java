package dev.bluestep.tokens;

/**
 * Why a mint was refused, before anything was written: the one reason a {@link TokenRefusedException} carries. A
 * store maps each to its own answer (a status, a wire reason); the module decides only which applies.
 */
public enum TokenRefusal {
	/** The request names no scope. */
	NO_SCOPE,
	/** A requested value is no {@code TokenScope} spelling (or is null). */
	UNKNOWN_SCOPE,
	/** A requested scope may not be held by a token of this kind (a global-only scope on a tenant user's token). */
	SCOPE_NOT_ALLOWED,
	/** The alias is blank, longer than {@value TokenAlias#MAX_CODE_POINTS} characters, or holds a control
	 *  character. */
	ALIAS_INVALID,
	/** The expiry is not in the future. */
	EXPIRY_NOT_IN_FUTURE,
	/** The minter may not mint this token: {@code System} never mints, and an organization administrator never mints
	 *  a global user's token. */
	MINTER_NOT_ALLOWED,
	/** The owner already has a token with this alias (expired ones included, until revoked). */
	ALIAS_TAKEN,
	/** The owner already holds {@value TokenLimits#OWNER_LIVE_LIMIT} live tokens. */
	OWNER_LIMIT,
	/** The tenant already holds {@value TokenLimits#TENANT_LIVE_LIMIT} live tenant-user tokens. */
	TENANT_LIMIT,
	/** The generated token's hash already names a token: all but impossible with 192 random bits; try again. */
	COLLISION
}
