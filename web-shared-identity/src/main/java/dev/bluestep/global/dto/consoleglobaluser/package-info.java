/**
 * Wire shapes for the Console's global-user directory (from 6.13.0): what the gateway's Console reads about global
 * users, read only, for true-supers.
 *
 * <ul>
 *   <li>{@link ConsoleGlobalUserPage} is one page of the directory: {@link ConsoleGlobalUser} accounts in surname then
 *       forename order, with an opaque cursor for the next page.</li>
 *   <li>{@link ConsoleGlobalUserDetail} is one account with what the directory leaves out: its access tokens'
 *       metadata ({@link ConsoleAccessToken}), its tenant grants ({@link ConsoleTenantAccess}), its standing
 *       history-manager grant ({@link ConsoleHistoryManagerGrant}) and its catalog scope
 *       ({@link ConsoleCatalogScope}).</li>
 *   <li>{@link ConsoleActor} and {@link ConsoleReseller} name a global user and a reseller by key, with the name
 *       web-global holds for them.</li>
 *   <li>{@link GlobalUserFilter} and {@link GlobalUserKind} (from 6.17.0) narrow the page on the server: the query
 *       parameters, and the one rule that says what kind of account a record is.</li>
 *   <li>{@link ConsoleGlobalUserDisabledRequest} and {@link ConsoleGlobalUserWriteRefusal} (from 6.18.0) are the
 *       Console's first writes: a true-super turns one account off or on (behind a step-up), or revokes one of its
 *       tokens by id. The acting account rides in a header, never the body.</li>
 *   <li>{@link ConsoleGlobalUserEndorsementsRequest} (from 6.20.0) changes one account's platform endorsements: the
 *       catalog ids to hold and which of its unrecognized tokens to keep; from 6.52.0 also custom tokens to add (free
 *       text held to {@link ConsoleGlobalUserEndorsementsRequest#customTokenRefusal}). Never the ciphertext.</li>
 *   <li>{@link ConsoleLinkedAccountUnlinkRequest} (from 6.22.0) unlinks one linked sign-in identity, named by its
 *       opaque {@link ConsoleLinkedAccount#id} in the path; {@link ConsoleLinkedAccountUnlinked} answers the account as
 *       it now stands and the {@link SignInMethod}s that remain.</li>
 *   <li>{@link ConsoleGlobalUserPasswordResetRequest} (from 6.42.0) sends one account a password reset code, and says
 *       whether the acting super confirms an address the account holder has not;
 *       {@link ConsoleGlobalUserPasswordResetSent} (from 6.33.0) answers where it went.</li>
 *   <li>{@link ConsoleGlobalUserProfileRequest} (from 6.46.0) corrects another account's names, username and address,
 *       the address stored unconfirmed; {@link ConsoleGlobalUserKindRequest} (from 6.46.0) changes its kind, the
 *       super flag and reseller together. Both answer the {@link ConsoleGlobalUserDetail}.</li>
 * </ul>
 *
 * <h2>What never travels here</h2>
 *
 * <p>No credential or anything derived from one, no token secret and no token hash (a token is its row's
 * {@code id}), no stored form, no {@code attribs} ciphertext, and no linked account's full subject: a linked account
 * is its issuer, a provider class, the subject's last four characters and, from 6.22.0, an opaque id derived from
 * the issuer and the subject ({@link ConsoleLinkedAccount#idOf}), so the pair that signs a person in is never on this
 * wire. The id hides the subject, but anyone already holding a candidate pair can confirm a link with it. A
 * {@link SignInMethod} names a kind of credential that remains, never the credential.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}: a value web-global holds
 * nothing for is absent.</p>
 */
@NullMarked
package dev.bluestep.global.dto.consoleglobaluser;

import org.jspecify.annotations.NullMarked;
