package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /my-account/password-instead} (6.60.0, CU-1k5g91bvd89): the acting account, which signs in through a
 * single sign-on provider, switches to a password. In one change web-global stores the password one way (Argon2id),
 * removes every linked identity, and moves the credential counter, so the account signs in with the password from then
 * on (ruling 40: a linked account signs in only through its provider). Behind a step-up ticket
 * ({@code B6P-Step-Up-Ticket}) proven through the provider or a mailed code, never a password. Answered {@code 200}
 * {@link MySignInsChanged}, its {@code credentialVersion} present.
 *
 * <p>The password is checked by {@link MyPasswordChangeRequest}'s length and breach rules
 * ({@link MyAccountWriteRefusal.Reason#PASSWORD_TOO_SHORT}, {@link MyAccountWriteRefusal.Reason#PASSWORD_REJECTED}), but
 * never against a stored one: a dormant password the account no longer signs in with may be set again. Refused
 * ({@link MyAccountWriteRefusal}) as {@link MyAccountWriteRefusal.Reason#NOT_LINKED} when nothing is linked;
 * {@link MyAccountWriteRefusal.Reason#SIGN_IN_CHANGE_NOT_ALLOWED} for a kind whose sign-in is bound;
 * {@link MyAccountWriteRefusal.Reason#LINKED_ACCOUNTS_UNREADABLE} when the account's stored identities cannot all be read;
 * {@link MyAccountWriteRefusal.Reason#STEP_UP_STALE} when the step-up ticket's factor is older than the change allows.
 * {@link #toString()} leaves the password out.</p>
 *
 * @param newPassword the new password as typed; at most {@value MyPasswordChangeRequest#MAX_PASSWORD} characters read
 *                    at all
 */
public record MyPasswordInsteadRequest(@NotNull @Size(max = MyPasswordChangeRequest.MAX_PASSWORD) String newPassword) {

	/** Requires the password. */
	public MyPasswordInsteadRequest {
		Objects.requireNonNull(newPassword, "newPassword");
	}

	/** Never the password. */
	@Override
	public String toString() {
		return "MyPasswordInsteadRequest[newPassword=<redacted>]";
	}
}
