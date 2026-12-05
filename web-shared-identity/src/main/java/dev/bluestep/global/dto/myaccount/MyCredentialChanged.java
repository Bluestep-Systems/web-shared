package dev.bluestep.global.dto.myaccount;

import java.time.Instant;
import java.util.Objects;

/**
 * The answer of {@code PUT /my-account/credential} (6.33.0): the password is changed. The gateway binds the session the
 * change came from to {@link #credentialVersion}, so its recheck keeps it, and ends every other session of the account.
 *
 * @param credentialVersion the account's credential counter after the change
 * @param changedAt         when it changed
 */
public record MyCredentialChanged(long credentialVersion, Instant changedAt) {

	public MyCredentialChanged {
		Objects.requireNonNull(changedAt, "changedAt");
	}
}
