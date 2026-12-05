/**
 * Wire shapes for global-user invitations (from 6.23.0, CU-1k5g91btqy3, GI0): a fleet super sets up what an account
 * will be and gets a single-use link; the person who opens it chooses their own names and signs in with single
 * sign-on, and only then does the account exist.
 *
 * <ul>
 *   <li>The Console's side (the gateway's key, a fleet super acting in {@code B6P-Acting-Global-User}):
 *       {@link GlobalUserInvite} as the Console lists it, {@link GlobalUserInviteCreateRequest} and the
 *       {@link GlobalUserInviteCreated} answer that carries the link's secret once, and
 *       {@link AdministratorGrantAvailabilityRequest} / {@link AdministratorGrantAvailability}: which organizations'
 *       tenant web can take the organization-administrator grant now.</li>
 *   <li>The invitee's side (no session: the secret, or the single sign-on ticket, is the authority):
 *       {@link GlobalUserInvitationRequest} reads {@link GlobalUserInvitation}, what the link offers;
 *       {@link GlobalUserInvitationSsoTicketRequest} makes a {@link GlobalUserInvitationSsoTicket};
 *       {@link GlobalUserInvitationSsoAcceptRequest} redeems it with the provider's verified identity and answers
 *       {@link GlobalUserInvitationAccepted}.</li>
 *   <li>{@link GlobalUserInviteRefusal} is every refusal, with the status its reason names.</li>
 * </ul>
 *
 * <h2>Bound invitations (6.30.0, CU-1k5g91btxjk)</h2>
 *
 * <p>The inviter binds the invitee's address ({@link GlobalUserInviteCreateRequest#email}) and, for a reseller super or
 * global user, their US or Canada mobile ({@link GlobalUserInviteCreateRequest#phone}). The invitee proves both: the
 * phone by a texted code ({@code /texts} answers {@link GlobalUserInvitationCodeSent}, {@code /text-checks} takes
 * {@link GlobalUserInvitationCodeRequest}), the address by single sign-on whose verified address is the bound one (or,
 * once the mail relay works, a mailed code, {@link GlobalUserInvitationCodeAcceptRequest}). A fleet super's invitation
 * needs single sign-on in the tenant the invite policy stamped instead, and no phone. Both proofs done, the account is
 * made switched off; a fleet super then confirms it ({@code /{id}/confirm}), or it lapses at the invitation's expiry.
 * The Console corrects a bound address ({@link GlobalUserInviteEmailCorrection}, a new link) or phone
 * ({@link GlobalUserInvitePhoneCorrection}), reads {@link GlobalUserInviteSummary} and {@link GlobalUserInviteOptions},
 * and each row carries {@link GlobalUserInviteActions}. The gateway asks {@link GlobalUserInviteAwaitingRequest} for a
 * switched-off account at sign-in.</p>
 *
 * <h2>Phone per kind (6.32.0, CU-1k5g91btxx4)</h2>
 *
 * <p>{@link GlobalUserInviteOptions#phoneKinds} says, for each kind, whether a create gives a phone
 * ({@link InvitePhoneRequirement#REQUIRED}), gives none for now ({@link InvitePhoneRequirement#NOT_COLLECTED}: texts are
 * off, so the email proof and the inviter's confirmation stand alone) or never gives one
 * ({@link InvitePhoneRequirement#REFUSED}, a fleet super's). An invitation keeps what it was made with: one bound to a
 * phone still needs its proof after the requirement changes.</p>
 *
 * <h2>What never travels here</h2>
 *
 * <p>Only the {@link GlobalUserInviteCreated} answer carries a link's secret, and only the ticket answer a ticket; web-global
 * keeps neither, only their SHA-256. Codes are never answered at all, and kept only as an HMAC. The invitee's view never
 * carries the endorsements, the Console's label, or the full address or number (only masked hints). Every record that
 * carries a secret, a ticket, a subject, a code, a password, a bound address or a number prints it redacted.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.globaluserinvite;

import org.jspecify.annotations.NullMarked;
