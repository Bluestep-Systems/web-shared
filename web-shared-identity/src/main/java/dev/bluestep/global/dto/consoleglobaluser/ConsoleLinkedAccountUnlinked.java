package dev.bluestep.global.dto.consoleglobaluser;

import java.util.List;
import java.util.Objects;

/**
 * What an unlink answers (6.22.0, CU-1k5g91bqj9m): the account as it now stands, and the ways it can still sign in.
 *
 * @param detail    the account's detail after the unlink, its endorsements included
 * @param remaining the sign-in methods left, in {@link SignInMethod} order, never empty (an unlink that would leave
 *                  none is refused {@link ConsoleGlobalUserWriteRefusal.Reason#LAST_SIGN_IN_METHOD}). Without
 *                  {@link SignInMethod#LINKED} the person can no longer sign in at the gateway, which is SSO-only
 */
public record ConsoleLinkedAccountUnlinked(ConsoleGlobalUserDetail detail, List<SignInMethod> remaining) {

	/** Requires both (an omitted one binds to null whatever the null-marking says). */
	public ConsoleLinkedAccountUnlinked {
		Objects.requireNonNull(detail, "detail");
		Objects.requireNonNull(remaining, "remaining");
		remaining = List.copyOf(remaining);
	}
}
