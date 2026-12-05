package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code PUT /my-account/profile} (6.33.0, CU-1k5g91btxz7): the acting account changes its own names and, behind a
 * step-up ticket ({@code B6P-Step-Up-Ticket}), its username. Nothing else on the account moves: never the email (that is
 * {@link MyEmailChangeRequest}), the super or reseller flags, the endorsements, the expiry stamps or the linked sign-ins.
 *
 * <p>A username that differs from the stored one (case included) needs the ticket ({@code STEP_UP_REQUIRED} without it)
 * and is unique case-insensitively ({@code USERNAME_TAKEN}); the account's email is told. Names only need no ticket.</p>
 *
 * @param expectedVersion the version the account was read with ({@code ETag} of {@code GET /my-account}, unquoted);
 *                        another is {@code VERSION_MISMATCH}
 * @param firstName       1 to {@value #MAX_NAME} characters once trimmed
 * @param lastName        1 to {@value #MAX_NAME} characters once trimmed
 * @param username        as {@link #USERNAME_PATTERN}
 */
public record MyProfileUpdateRequest(@NotNull @Size(max = MAX_VERSION) String expectedVersion,
		@NotNull @Size(max = MAX_FIELD) String firstName, @NotNull @Size(max = MAX_FIELD) String lastName,
		@NotNull @Size(max = MAX_FIELD) String username) {

	/** The longest version tag. */
	public static final int MAX_VERSION = 64;

	/** The longest first or last name, once trimmed. */
	public static final int MAX_NAME = 100;

	/** The longest member read at all, before it is checked. */
	public static final int MAX_FIELD = 1000;

	/** A username: 3 to 64 letters, digits, dots, underscores and hyphens, as an invitation's. */
	public static final String USERNAME_PATTERN = "^[A-Za-z0-9._-]{3,64}$";

	/** Requires every member. */
	public MyProfileUpdateRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
		Objects.requireNonNull(firstName, "firstName");
		Objects.requireNonNull(lastName, "lastName");
		Objects.requireNonNull(username, "username");
	}
}
