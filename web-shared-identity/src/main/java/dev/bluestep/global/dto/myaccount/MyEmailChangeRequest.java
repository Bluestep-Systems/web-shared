package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /my-account/email-change} (6.33.0, CU-1k5g91btxz7): the acting account asks to change its email, behind a
 * step-up ticket ({@code B6P-Step-Up-Ticket}). Nothing changes yet: web-global mails a six-digit code to the new
 * address, and the change takes effect only when that code is typed ({@link MyEmailConfirmRequest}). Asking again
 * replaces the pending change and its code.
 *
 * @param expectedVersion the version the account was read with; another is {@code VERSION_MISMATCH}
 * @param newEmail        one plain address, at most {@value #MAX_EMAIL} characters; one in another account's
 *                        required domain rule is {@code EMAIL_DOMAIN_REQUIRED}; one another account (or a live
 *                        invitation) holds is mailed a code all the same, and refused {@code EMAIL_TAKEN} at the
 *                        confirmation
 */
public record MyEmailChangeRequest(@NotNull @Size(max = MyProfileUpdateRequest.MAX_VERSION) String expectedVersion,
		@NotNull @Size(max = MyProfileUpdateRequest.MAX_FIELD) String newEmail) {

	/** The longest address. */
	public static final int MAX_EMAIL = 254;

	/** Requires both members. */
	public MyEmailChangeRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
		Objects.requireNonNull(newEmail, "newEmail");
	}

	/** Never the address. */
	@Override
	public String toString() {
		return "MyEmailChangeRequest[expectedVersion=" + expectedVersion + ", newEmail=<redacted>]";
	}
}
