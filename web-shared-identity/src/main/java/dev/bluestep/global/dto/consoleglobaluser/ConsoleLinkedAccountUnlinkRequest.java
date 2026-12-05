package dev.bluestep.global.dto.consoleglobaluser;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The Console's unlink of one linked sign-in identity from a global user (from 6.22.0, CU-1k5g91bqj9m): the body of
 * {@code POST /console-global-users/{classid}/{seqnum}/linked-accounts/{id}/unlink}, where {@code id} is the link's
 * {@link ConsoleLinkedAccount#id}. The acting fleet super rides in {@code B6P-Acting-Global-User}
 * ({@code MyAccountHeaders.ACTING_GLOBAL_USER_HEADER}) and their step-up ticket in {@code B6P-Step-Up-Ticket}
 * ({@code StepUpHeaders.STEP_UP_TICKET_HEADER}), never in the body.
 *
 * <p>Only the one link: this is not the whole-record write, and nothing here can add a link, or reach the account's
 * credential, super flag, reseller, e-mail, username or endorsements. The subject never travels.</p>
 *
 * @param expectedVersion the {@link ConsoleGlobalUser#version} the Console read the account at, unchanged; a write
 *                        against any other version is refused ({@link ConsoleGlobalUserWriteRefusal.Reason#VERSION_MISMATCH})
 */
public record ConsoleLinkedAccountUnlinkRequest(
		@NotBlank @Size(max = ConsoleGlobalUserDisabledRequest.MAX_VERSION) String expectedVersion) {

	/** Requires the version (an omitted one binds to null whatever the null-marking says). */
	public ConsoleLinkedAccountUnlinkRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
	}
}
