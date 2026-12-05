/**
 * Wire shapes for the gateway's sign-in code mail through web-global's mail relay (6.33.0, CU-1k5g91btxz7, ruling 34):
 * {@code POST /sign-in-codes}, the gateway's key only. The gateway makes the code and keeps it; web-global mails it to
 * the address it holds for the account, which the gateway never chooses, from its own {@code sign-in-code} template,
 * never queued and never stored.
 *
 * <ul>
 *   <li>{@code 202}, no body: the relay took it.</li>
 *   <li>A {@link SignInCodeMailRefusal}: {@code 409 NO_ADDRESS} (no such account, turned off, or no address),
 *       {@code 429 RATE_LIMITED} with {@code Retry-After}, {@code 503 MAIL_UNAVAILABLE} (the relay is off or did not take
 *       it, or web-global's switch {@code global.mail.sign-in-codes.enabled} is off).</li>
 * </ul>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.signincode;

import org.jspecify.annotations.NullMarked;
