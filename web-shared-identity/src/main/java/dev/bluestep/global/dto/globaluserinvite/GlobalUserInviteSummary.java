package dev.bluestep.global.dto.globaluserinvite;

/**
 * {@code GET /console-global-user-invites/summary} (6.30.0, CU-1k5g91btxjk): the "waiting for you to confirm" counts,
 * only over invitations the acting account may confirm.
 *
 * @param awaitingConfirmation   invitations waiting for a confirmation the acting account may give
 * @param awaitingMyConfirmation of those, the ones the acting account made
 */
public record GlobalUserInviteSummary(int awaitingConfirmation, int awaitingMyConfirmation) {
}
