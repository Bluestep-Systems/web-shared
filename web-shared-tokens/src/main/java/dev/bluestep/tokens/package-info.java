/**
 * The code every platform-token store needs (from web-shared 6.31.0): web-global's store of global users' tokens and
 * web's store of a tenant's own users' tokens (its {@code platform_token} table, in the tenant's schema) both build on
 * it, so both mint the same format and refuse the same things for the same reasons.
 *
 * <ul>
 *   <li><b>Format and routing:</b> {@link dev.bluestep.tokens.TokenPrefix} (which store a presented token belongs to,
 *       from its prefix alone), {@link dev.bluestep.tokens.TokenKind} (whose token it is),
 *       {@link dev.bluestep.tokens.RawToken} (the secret), {@link dev.bluestep.tokens.TokenGenerator} and
 *       {@link dev.bluestep.tokens.TokenHash} (what a store keeps).</li>
 *   <li><b>Rules:</b> {@link dev.bluestep.tokens.MintPolicy} (scopes, alias, expiry, minter),
 *       {@link dev.bluestep.tokens.TokenLimits} (the live caps), {@link dev.bluestep.tokens.TokenEvent} (what a mint
 *       or revoke records). A refusal is a {@link dev.bluestep.tokens.TokenRefusedException} carrying one
 *       {@link dev.bluestep.tokens.TokenRefusal}, and never an id.</li>
 *   <li><b>The store interface and the flows:</b> {@link dev.bluestep.tokens.TokenStore} (and
 *       {@link dev.bluestep.tokens.TenantTokenStore}) is what a store implements;
 *       {@link dev.bluestep.tokens.PlatformTokens} runs mint, revoke and lookup over it.</li>
 * </ul>
 *
 * <p>No Spring, no persistence: a store brings its own transactions and SQL. Every flow is meant to run inside one
 * transaction of the caller's, which holds the lock {@link dev.bluestep.tokens.TokenStore#lockLiveSet} takes until it
 * ends.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. A record component that may be absent is a {@code @Nullable} value read
 * through an {@code optX()} accessor; a component is never {@code Optional<T>}.</p>
 */
@NullMarked
package dev.bluestep.tokens;

import org.jspecify.annotations.NullMarked;
