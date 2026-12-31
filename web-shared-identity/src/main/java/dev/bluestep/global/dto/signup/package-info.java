/**
 * Wire shapes for self sign-up by email (6.56.0, CU-1k5g91bvd81): a person with no invitation makes their own account
 * with a six-digit code mailed to their address. web-global serves it to the gateway's key only, under
 * {@code /sign-ups}. The account is a plain user: enabled, its address confirmed, no tenant, no reseller, not a super.
 *
 * <ul>
 *   <li>{@code POST /sign-ups/requests} ({@link SignUpStartRequest}): {@code 202} {@link SignUpStarted}, whatever the
 *       address is, as long as it is shaped like one. An address no account holds confirmed is mailed a code; one an
 *       enabled account holds confirmed is mailed "you already have an account" in its place; one only a turned-off
 *       account holds, or one whose mails for now are used up, is mailed nothing. The work happens after the answer, so
 *       its timing says nothing either. Past web-global's fleet-wide ceiling on starts, every address alike is
 *       {@code 429} {@link SignUpRefusal.Reason#RATE_LIMITED} with a retry-after, decided before the address is looked
 *       at.</li>
 *   <li>{@code POST /sign-ups/completions} ({@link SignUpCompletionRequest}): {@code 200} {@link SignUpCompleted}, the
 *       account made, its password stored one way, the code spent; or a {@link SignUpRefusal}. No code asked for, a
 *       wrong one, and an address that has an account all answer alike ({@code CODE_INVALID}).</li>
 *   <li>{@code POST /sign-ups/provider-completions} ({@link SignUpProviderCompletionRequest}, 6.60.0,
 *       CU-1k5g91bvd86): {@code 200} {@link SignUpCompleted}, the account made with no password and the single sign-on
 *       identity the request names linked to it, the code spent; or a {@link SignUpRefusal}. The code is mailed by the
 *       same request route and proves the address; the provider's word on it never counts. An identity an account
 *       already carries is {@code IDENTITY_LINKED}.</li>
 * </ul>
 *
 * <p>From 6.65.0 (CU-1k5g91bw0h3) the three requests may carry {@code browserMark}, the mark the gateway gave the
 * browser: a code then belongs to the address and that browser, so nobody else's start, wrong tries or right code
 * reaches it. A start with no mark is an older gateway's, and its code is one any browser with no code of its own may
 * use. A completion with no mark (an older gateway's, or a browser that lost its mark) is compared only with a code asked
 * for with none; the code of a marked start answers it {@code CODE_INVALID}. Additive: a web-global before 6.65.0 ignores
 * the member.</p>
 *
 * <p>Every route answers {@code 503} {@code SIGN_UP_UNAVAILABLE} while web-global's switch
 * ({@code global.self-service.sign-up.enabled}) is off or the relay or the code key is not in place. Nobody is signed
 * in by web-global: the gateway does that with the key {@link SignUpCompleted} names.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.signup;

import org.jspecify.annotations.NullMarked;
