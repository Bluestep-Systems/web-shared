package dev.bluestep.global.dto.signup;

import java.util.Objects;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * The answer of a completed sign-up (6.56.0): the account that was made, so the gateway can sign the person in. Only the
 * gateway sees it.
 *
 * @param user the new account
 */
public record SignUpCompleted(GlobalUserKey user) {

	public SignUpCompleted {
		Objects.requireNonNull(user, "user");
	}
}
