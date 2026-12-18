package dev.bluestep.global.dto.myaccount;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.consoleglobaluser.ConsoleLinkedAccount;

/**
 * The answer of the account's three sign-in changes (6.60.0, CU-1k5g91bvd89): {@link MyLinkRequest},
 * {@link MySignInRemovalRequest} and {@link MyPasswordInsteadRequest}. The gateway ends the account's other sessions
 * and, after a password instead, binds the session the change came from to {@link #credentialVersion}.
 *
 * <p>A reader may ignore {@link #linkedAccounts}: the gateway reads the account again after the change, and the list's
 * {@link dev.bluestep.global.dto.consoleglobaluser.LinkedAccountProvider} has no fallback for a provider this reader
 * does not know, so a reader that binds it must be as new as the writer.</p>
 *
 * @param linkedAccounts    the account's linked identities after the change, each as the Console shows it (never the
 *                          subject); empty after a password instead
 * @param credentialVersion the account's credential counter after the change, when the change moved it (a password
 *                          instead); absent otherwise, and then left off the wire
 * @param at                when it changed
 */
public record MySignInsChanged(List<ConsoleLinkedAccount> linkedAccounts,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long credentialVersion, Instant at) {

	/** Requires the list and the time; the list is copied. */
	public MySignInsChanged {
		linkedAccounts = List.copyOf(Objects.requireNonNull(linkedAccounts, "linkedAccounts"));
		Objects.requireNonNull(at, "at");
	}

	/** {@link #credentialVersion}, as an {@code OptionalLong}: empty when the change did not move it. */
	public OptionalLong optCredentialVersion() {
		return credentialVersion == null ? OptionalLong.empty() : OptionalLong.of(credentialVersion);
	}
}
