package dev.bluestep.global.dto.consoleglobaluser;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The Console's "Send password reset" (from 6.42.0, CU-1k5g91buy2y): the body of
 * {@code POST /console-global-users/{classid}/{seqnum}/password-reset}, which had none before. The acting fleet super
 * rides in {@code B6P-Acting-Global-User} ({@code MyAccountHeaders.ACTING_GLOBAL_USER_HEADER}) and their step-up ticket
 * in {@code B6P-Step-Up-Ticket} ({@code StepUpHeaders.STEP_UP_TICKET_HEADER}), never in the body.
 *
 * <p>The address itself never travels: the version says which one the acting super was shown.</p>
 *
 * <p>Confirming writes nothing to the account, so its version does not move and a send can be repeated with the same
 * one. The address becomes confirmed when the account holder completes the reset with the code mailed there, and only
 * if the account still holds that address; until then they complete it by username, since an unconfirmed address is no
 * login.</p>
 *
 * @param expectedVersion the {@link ConsoleGlobalUser#version} the Console read the account at, unchanged; a send
 *                        against any other version is refused ({@link ConsoleGlobalUserWriteRefusal.Reason#VERSION_MISMATCH}),
 *                        so the code goes to the address the acting super saw
 * @param confirmsEmail   true when the acting super says the account's unconfirmed address is the account holder's, so
 *                        the code may go there. False sends only to a confirmed address, as before 6.42.0
 *                        ({@link ConsoleGlobalUserWriteRefusal.Reason#RESET_NOT_OFFERED} otherwise). No effect on an
 *                        address already confirmed. An acting super who confirms their own address is refused
 *                        ({@link ConsoleGlobalUserWriteRefusal.Reason#SELF_MODIFICATION}). Required: a body that omits
 *                        it is refused (400), never read as true
 */
public record ConsoleGlobalUserPasswordResetRequest(
		@NotBlank @Size(max = ConsoleGlobalUserDisabledRequest.MAX_VERSION) String expectedVersion,
		boolean confirmsEmail) {

	/** Requires the version (an omitted one binds to null whatever the null-marking says). */
	public ConsoleGlobalUserPasswordResetRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
	}
}
