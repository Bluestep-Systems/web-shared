package dev.bluestep.global.dto.consoleglobaluser;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The Console's delete of one global user (from 6.51.0, CU-1k5g91bvd81): the body of
 * {@code POST /console-global-users/{classid}/{seqnum}/deletion}. The acting true super rides in
 * {@code B6P-Acting-Global-User} ({@code MyAccountHeaders.ACTING_GLOBAL_USER_HEADER}) and their step-up ticket in
 * {@code B6P-Step-Up-Ticket} ({@code StepUpHeaders.STEP_UP_TICKET_HEADER}), never in the body. {@code 204} when the
 * account is gone.
 *
 * <p>Only an account that is safe to remove goes: a plain user with no tenant and no activity beyond its own sign-in,
 * password and profile, which is what a self sign-up leaves. Any other is refused
 * ({@link ConsoleGlobalUserWriteRefusal.Reason#NOT_REMOVABLE}); an account that is in use is turned off instead.</p>
 *
 * @param expectedVersion the {@link ConsoleGlobalUser#version} the Console read the account at, unchanged; a delete
 *                        against any other version is refused ({@link ConsoleGlobalUserWriteRefusal.Reason#VERSION_MISMATCH})
 */
public record ConsoleGlobalUserDeleteRequest(@NotBlank @Size(max = MAX_VERSION) String expectedVersion) {

	/** The longest version tag accepted, as {@link ConsoleGlobalUserDisabledRequest#MAX_VERSION}. */
	public static final int MAX_VERSION = ConsoleGlobalUserDisabledRequest.MAX_VERSION;

	/** Requires the version (an omitted one binds to null whatever the null-marking says). */
	public ConsoleGlobalUserDeleteRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
	}
}
