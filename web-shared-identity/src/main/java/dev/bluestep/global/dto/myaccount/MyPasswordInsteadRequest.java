package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /my-account/password-instead} (6.61.0, CU-1k5g91bvd89): the acting account, which signs in through a
 * single sign-on provider, switches to a password. In one change web-global stores the password one way (Argon2id),
 * removes every linked identity, and moves the credential counter, so the account signs in with the password from then
 * on (ruling 40: a linked account signs in only through its provider). Behind a step-up ticket
 * ({@code B6P-Step-Up-Ticket}) proven through the provider or a mailed code, never a password. Answered {@code 200}
 * {@link MySignInsChanged}, its {@code credentialVersion} present.
 *
 * <p>The password is checked as {@link MyPasswordChangeRequest}'s is. Refused ({@link MyAccountWriteRefusal}) as
 * {@link MyAccountWriteRefusal.Reason#NOT_LINKED} when nothing is linked, and
 * {@link MyAccountWriteRefusal.Reason#SIGN_IN_CHANGE_NOT_ALLOWED} for a kind whose sign-in is bound.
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
