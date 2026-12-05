package dev.bluestep.global.dto.passwordreset;

import java.util.Objects;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * The answer of a completed reset (6.33.0): whose password was set, so the gateway can end that account's sessions and
 * clear its sign-in lockout. Only the gateway sees it; the person is told only that the password is set.
 *
 * @param user              the account
 * @param credentialVersion its credential counter after the change
 */
public record PasswordResetCompleted(GlobalUserKey user, long credentialVersion) {

	public PasswordResetCompleted {
		Objects.requireNonNull(user, "user");
	}
}
