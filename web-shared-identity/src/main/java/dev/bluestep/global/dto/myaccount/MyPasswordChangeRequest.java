package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code PUT /my-account/credential} (6.33.0, CU-1k5g91btxz7): the acting account sets its own password, behind a
 * step-up ticket ({@code B6P-Step-Up-Ticket}). The gateway turns the person's current password into that ticket by the
 * step-up password check, so the current password is the "confirm it's you" proof and never travels here. An account
 * whose stored credential is still reversible cannot step up by password and resets it instead.
 *
 * <p>web-global checks the password (the shared rule: at least twelve characters, not in the breach corpus, not the
 * current one), stores it one way (Argon2id), and moves the credential counter. {@link #toString()} leaves it out.</p>
 *
 * @param newPassword the new password as typed; at most {@value #MAX_PASSWORD} characters read at all
 */
public record MyPasswordChangeRequest(@NotNull @Size(max = MAX_PASSWORD) String newPassword) {

	/** The longest password web-global reads at all. */
	public static final int MAX_PASSWORD = 1000;

	/** Requires the password. */
	public MyPasswordChangeRequest {
		Objects.requireNonNull(newPassword, "newPassword");
	}

	/** Never the password. */
	@Override
	public String toString() {
		return "MyPasswordChangeRequest[newPassword=<redacted>]";
	}
}
