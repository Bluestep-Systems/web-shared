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
 * <h2>What never travels here</h2>
 *
 * <p>Only the {@link GlobalUserInviteCreated} answer carries a link's secret, and only the ticket answer a ticket; web-global
 * keeps neither, only their SHA-256. The invitee's view never carries the endorsements or the Console's label. Every
 * record that carries a secret, a ticket or a subject prints it redacted.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.globaluserinvite;

import org.jspecify.annotations.NullMarked;
