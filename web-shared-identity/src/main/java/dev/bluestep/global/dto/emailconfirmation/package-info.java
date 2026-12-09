/**
 * Wire shapes for confirming an account's address after a single sign-on (6.37.0, CU-1k5g91bubbb; ruling 2026-12-08:
 * a provider's {@code email_verified} never counts, BlueStep confirms an address by its own code). The gateway's key
 * only. When a sign-on through Microsoft or Google matches an account whose address BlueStep has not confirmed, the
 * gateway asks web-global to mail a code to the address it holds for the account (which the gateway never chooses) and
 * signs the person in once they type it; a right code stores the address confirmed.
 *
 * <ul>
 *   <li>{@code POST /email-confirmations}, an {@link EmailConfirmationRequest}: {@code 202} with an
 *       {@link EmailConfirmationSent} when the relay took the code.</li>
 *   <li>{@code POST /email-confirmations/checks}, an {@link EmailConfirmationCheckRequest}: {@code 204}, no body, when
 *       the code was right and the address is now confirmed.</li>
 *   <li>Either answers an {@link EmailConfirmationRefusal} otherwise, with the status its reason names.</li>
 * </ul>
 *
 * <p>Both name the identity the sign-on matched, and web-global answers {@code NOT_LINKED} unless the account still
 * holds it and is on: the key alone cannot mail a code to an account that does not sign in through a provider.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.emailconfirmation;

import org.jspecify.annotations.NullMarked;
