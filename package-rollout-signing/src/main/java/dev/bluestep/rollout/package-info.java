/**
 * The package rollout relay's shared wire ({@code dev.bluestep:package-rollout-signing}; R-106, R-133): what the
 * gateway and web-global agree on for web-global's {@code package-rollout} surface (contract 6.42.0), depended on by
 * both.
 *
 * <ul>
 *   <li>{@link dev.bluestep.rollout.RolloutClaims}: which call (operation, and a tenant's call's tenant
 *       and sets, {@link dev.bluestep.rollout.RolloutCall}), who pushed what, for which pending push, until when. The gateway
 *       signs them on every call ({@link dev.bluestep.rollout.RolloutSignatures#sign}); web-global verifies the
 *       signature and the expiry, binds the claims to the request, and re-checks the pusher's authority.</li>
 *   <li>{@link dev.bluestep.rollout.SystemReadClaims} (1.1.0; a nonce in 1.1.1): the gateway's system read claim,
 *       the consumer read of one package for no person (its crash-recovery reconciler after a restart), each unlike
 *       every other. Accepted only where the consumer read verifies
 *       ({@link dev.bluestep.rollout.RolloutSignatures#verifyConsumerRead}); every other call refuses it.</li>
 *   <li>{@link dev.bluestep.rollout.RolloutSigningKeys}: the shared HMAC keys, read from one secret both sides mount,
 *       with room for a rotation.</li>
 *   <li>{@link dev.bluestep.rollout.PackageRolloutRefusal}: why web-global refused a call, for the gateway to branch
 *       on ({@link dev.bluestep.rollout.PackageRolloutRefusalReason#PUSHER_AUTHORITY_LOST} is "pusher authority
 *       lost").</li>
 *   <li>{@link dev.bluestep.rollout.PackageRolloutConsumers}: the fleet-wide consumer index, every namespace's answer
 *       put together, with each namespace that could not answer named rather than dropped (R-108).</li>
 * </ul>
 *
 * <p>Nothing here logs, and no type's {@code toString} renders a key, a token hash or a signature.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}.</p>
 */
@NullMarked
package dev.bluestep.rollout;

import org.jspecify.annotations.NullMarked;
