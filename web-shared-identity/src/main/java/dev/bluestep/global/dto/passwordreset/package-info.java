/**
 * Wire shapes for the signed-out password reset (6.33.0, CU-1k5g91btxz7): a six-digit code mailed to the account's
 * confirmed address, typed back with the new password. web-global serves it to the gateway's key only, under
 * {@code /password-resets}; nobody is signed in by it.
 *
 * <ul>
 *   <li>{@code POST /password-resets/requests} ({@link PasswordResetRequest}): {@code 202}, no body, whatever the login
 *       names: an account or none, one with no confirmed address, one that signs in only through single sign-on, a
 *       turned-off one, or one whose codes for the hour are used up. Only an enabled account with a confirmed address
 *       and a password of either kind (or none at all) is mailed. The work happens after the answer, so its timing says
 *       nothing either.</li>
 *   <li>{@code POST /password-resets/completions} ({@link PasswordResetCompletionRequest}): {@code 200}
 *       {@link PasswordResetCompleted}, the password set one way, the credential counter moved, the code spent; or a
 *       {@link PasswordResetRefusal}. An unknown login and a wrong code answer alike ({@code CODE_INVALID}).</li>
 * </ul>
 *
 * <p>Both answer {@code 503} {@code RESET_UNAVAILABLE} while web-global's switch
 * ({@code global.self-service.password-reset.enabled}) is off or the relay or the code key is not in place.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.passwordreset;

import org.jspecify.annotations.NullMarked;
