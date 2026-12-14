package dev.bluestep.global.dto.consoleglobaluser;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The Console's correction of another account's names, username and address (from 6.46.0, CU-1k5g91buy2y): the body
 * of {@code PUT /console-global-users/{classid}/{seqnum}/profile}. The acting fleet super rides in
 * {@code B6P-Acting-Global-User} ({@code MyAccountHeaders.ACTING_GLOBAL_USER_HEADER}) and their step-up ticket in
 * {@code B6P-Step-Up-Ticket} ({@code StepUpHeaders.STEP_UP_TICKET_HEADER}), never in the body. The answer is the
 * account's {@link ConsoleGlobalUserDetail} as it now stands.
 *
 * <p>The whole of these four: what the account should hold afterwards, each as the Console shows it. A member the
 * super did not touch is sent as it was read. Nothing else on the account is reached here: not its credential, kind,
 * reseller, endorsements or linked sign-ins. The acting super's own account is refused
 * ({@link ConsoleGlobalUserWriteRefusal.Reason#SELF_MODIFICATION}): their own is changed from My Account.</p>
 *
 * <p>A new address is stored <b>unconfirmed</b>, whatever the old one was: nobody has proven it yet. Both the old
 * address and the new one are told, every live reset code ends, and the acting super then gets the holder in with
 * {@link ConsoleGlobalUserPasswordResetRequest#confirmsEmail}. A new username is told to the account's address.</p>
 *
 * <p>Another fleet super's profile needs ENDORSE on the acting account
 * ({@link ConsoleGlobalUserWriteRefusal.Reason#ENDORSE_REQUIRED}), as a reset to one does: changing a super's address
 * and then sending it a reset would take the account over. An account an invitation made and is waiting to have
 * confirmed is refused ({@link ConsoleGlobalUserWriteRefusal.Reason#AWAITING_INVITE_CONFIRMATION}): the invitation
 * holds the address it proved, and corrects it itself.</p>
 *
 * @param expectedVersion the {@link ConsoleGlobalUser#version} the Console read the account at, unchanged; a write
 *                        against any other version is refused ({@link ConsoleGlobalUserWriteRefusal.Reason#VERSION_MISMATCH})
 * @param firstName       1 to {@value #MAX_NAME} characters once trimmed
 *                        ({@link ConsoleGlobalUserWriteRefusal.Reason#INVALID_NAME})
 * @param lastName        as {@code firstName}
 * @param username        {@link #USERNAME_PATTERN} once trimmed ({@link ConsoleGlobalUserWriteRefusal.Reason#INVALID_USERNAME}),
 *                        held by no other account, case ignored ({@link ConsoleGlobalUserWriteRefusal.Reason#USERNAME_TAKEN})
 * @param email           one plain address once trimmed ({@link ConsoleGlobalUserWriteRefusal.Reason#INVALID_EMAIL}), held by
 *                        no other account or live invitation, case ignored
 *                        ({@link ConsoleGlobalUserWriteRefusal.Reason#EMAIL_TAKEN}), in the domain the account's kind
 *                        requires, if any ({@link ConsoleGlobalUserWriteRefusal.Reason#EMAIL_DOMAIN_REQUIRED}). Null only
 *                        for an account that holds no address now: an address is never removed here
 *                        ({@link ConsoleGlobalUserWriteRefusal.Reason#INVALID_EMAIL}). The same address in another case is
 *                        no change
 */
public record ConsoleGlobalUserProfileRequest(
		@NotBlank @Size(max = ConsoleGlobalUserDisabledRequest.MAX_VERSION) String expectedVersion,
		@NotNull @Size(max = MAX_FIELD) String firstName,
		@NotNull @Size(max = MAX_FIELD) String lastName,
		@NotNull @Size(max = MAX_FIELD) String username,
		@Nullable @Size(max = MAX_FIELD) String email) {

	/** The longest first or last name, once trimmed: the column's width ({@code chk_globaluser_widths}). */
	public static final int MAX_NAME = 30;

	/** The longest member read at all, before it is checked. */
	public static final int MAX_FIELD = 1000;

	/**
	 * A username: 3 to 50 letters, digits, dots, underscores and hyphens (My Account's characters, to the column's width,
	 * {@code chk_globaluser_widths}).
	 */
	public static final String USERNAME_PATTERN = "^[A-Za-z0-9._-]{3,50}$";

	/** Requires every member but the address (an omitted one binds to null whatever the null-marking says). */
	public ConsoleGlobalUserProfileRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
		Objects.requireNonNull(firstName, "firstName");
		Objects.requireNonNull(lastName, "lastName");
		Objects.requireNonNull(username, "username");
	}

	/** {@link #email}, as an {@code Optional}. */
	public Optional<String> optEmail() {
		return Optional.ofNullable(email);
	}

	@Override
	public String toString() {
		return "ConsoleGlobalUserProfileRequest[expectedVersion=" + expectedVersion + ", email "
				+ (email == null ? "absent" : "present") + "]";
	}
}
