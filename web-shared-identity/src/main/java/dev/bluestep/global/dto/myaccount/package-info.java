/**
 * Wire shapes for the Console's My Account (from 6.14.0): what a signed-in global user reads about their own account
 * through the gateway, and the revoke of one of their own tokens. Any signed-in account may ask, super or not.
 *
 * <h2>Whose account</h2>
 *
 * <p>No path or body names a user. Every call carries {@link MyAccountHeaders#ACTING_GLOBAL_USER_HEADER}, which the
 * gateway sets from the browser session alone (never from a token or anything the client sends), and web-global
 * answers for that account only, on the gateway's key only.</p>
 *
 * <ul>
 *   <li>{@code GET /my-account}: {@code 200} {@link MyAccountResponse}.</li>
 *   <li>{@code DELETE /my-account/access-tokens/{id}}: {@code 204}, whether the token was deleted now or was already
 *       gone (another owner's id is "already gone" too, so nothing leaks about it).</li>
 * </ul>
 *
 * <h2>The account's own changes (6.33.0, CU-1k5g91btxz7)</h2>
 *
 * <p>Each behind its own switch in web-global, off unless an operator turns it on ({@link MySelfService} says which are
 * on), each written with one audit row, and each refused with a {@link MyAccountWriteRefusal} whose reason names the
 * status:</p>
 *
 * <ul>
 *   <li>{@code GET /my-account/self-service}: {@code 200} {@link MySelfService}.</li>
 *   <li>{@code PUT /my-account/credential} ({@link MyPasswordChangeRequest}, the {@code B6P-Step-Up-Ticket} header):
 *       {@code 200} {@link MyCredentialChanged}. The account's email is told.</li>
 *   <li>{@code PUT /my-account/profile} ({@link MyProfileUpdateRequest}; the ticket when the username changes):
 *       {@code 200} {@link MyAccountResponse}. A changed username is told to the account's email.</li>
 *   <li>{@code POST /my-account/email-change} ({@link MyEmailChangeRequest}, the ticket): {@code 202}
 *       {@link MyEmailChangeSent}; then {@code POST /my-account/email-change/confirmation}
 *       ({@link MyEmailConfirmRequest}): {@code 200} {@link MyAccountResponse}. The old address is told.</li>
 * </ul>
 *
 * <h2>The account's own sign-ins (6.61.0, CU-1k5g91bvd89)</h2>
 *
 * <p>Behind {@code global.self-service.sign-in-methods.enabled} ({@link MySelfService#signInMethods}), each with the
 * ticket, each answered {@code 200} {@link MySignInsChanged}, the account's email told. A kind whose sign-in is bound
 * changes none of them. The gateway alone calls these, after the step-up (and, to add, the provider's round trip).</p>
 *
 * <ul>
 *   <li>{@code POST /my-account/linked-accounts} ({@link MyLinkRequest}): add a provider's identity.</li>
 *   <li>{@code POST /my-account/linked-accounts/{id}/removal} ({@link MySignInRemovalRequest}): remove one while
 *       another stays.</li>
 *   <li>{@code POST /my-account/password-instead} ({@link MyPasswordInsteadRequest}): a password, and every identity
 *       removed (ruling 40 stays: a linked account signs in only through its provider).</li>
 * </ul>
 *
 * <p>From 6.33.0 {@code GET /my-account} and every answer carrying a {@link MyAccountResponse} also carry the account's
 * version as a strong {@code ETag}; a change's {@code expectedVersion} is that value, unquoted.</p>
 *
 * <p>A missing or malformed header, or one naming the retired System User, is {@code 400}. A missing or disabled
 * account is {@code 403} with a {@link MyAccountRefusal} ({@code ACCOUNT_DISABLED}). Every answer carries
 * {@code Cache-Control: no-store}.</p>
 *
 * <h2>What never travels here</h2>
 *
 * <p>No credential or anything derived from one, no token secret or hash (a token is its row's {@code id}), no
 * {@code attribs} ciphertext and no linked account's full subject, as in {@code dto.consoleglobaluser}, whose leaf
 * shapes these reuse. Also left out, because they are other people's or operators' details: who created or edited the
 * account, who granted its history-manager grant, the catalog scope's reason, the version tag, and the super and
 * disabled flags.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}: a value web-global holds
 * nothing for is absent.</p>
 */
@NullMarked
package dev.bluestep.global.dto.myaccount;

import org.jspecify.annotations.NullMarked;
