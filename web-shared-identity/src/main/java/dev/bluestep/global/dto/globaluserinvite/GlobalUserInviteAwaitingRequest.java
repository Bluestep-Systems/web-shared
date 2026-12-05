package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import jakarta.validation.constraints.NotNull;

/**
 * {@code POST /global-user-invitations/awaiting-confirmation} (6.30.0, CU-1k5g91btxjk): the gateway asks, for an account
 * its sign-in found switched off, whether that is because an invitation is waiting for its confirmation, so the person
 * is told to wait rather than that the account is disabled.
 *
 * @param user the account
 */
public record GlobalUserInviteAwaitingRequest(@NotNull GlobalUserKey user) {

	/** Requires the account. */
	public GlobalUserInviteAwaitingRequest {
		Objects.requireNonNull(user, "user");
	}
}
