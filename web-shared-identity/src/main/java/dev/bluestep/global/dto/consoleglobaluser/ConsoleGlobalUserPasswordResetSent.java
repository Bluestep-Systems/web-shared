package dev.bluestep.global.dto.consoleglobaluser;

import java.time.Instant;
import java.util.Objects;

/**
 * The answer of {@code POST /console-global-users/{classid}/{seqnum}/password-reset} (6.33.0, CU-1k5g91btxz7): a fleet
 * super sent the account a password reset code, behind the step-up ticket ({@code B6P-Step-Up-Ticket}) and the acting
 * header. The request has no body before 6.42.0, and a {@link ConsoleGlobalUserPasswordResetRequest} from 6.42.0 on. The
 * code is the signed-out reset's own: the account holder types it at {@code bluestep.net/signin/forgot} with a new
 * password. No administrator ever types or sees a password or the code.
 *
 * <p>Refusals are {@link ConsoleGlobalUserWriteRefusal}: the Console writes' own ({@code NOT_PERMITTED},
 * {@code SELF_MODIFICATION}, {@code STEP_UP_REQUIRED}, {@code WRITES_DISABLED}, {@code CONSOLE_ACCESS_REQUIRED}) and
 * 6.33.0's {@code RESET_NOT_OFFERED}, {@code RESET_LIMIT} and {@code RESET_UNAVAILABLE}; and (6.42.0)
 * {@code VERSION_MISMATCH}, {@code ENDORSE_REQUIRED} and {@code ENDORSEMENTS_UNAVAILABLE}.</p>
 *
 * @param maskedAddress the address the code went to, as a person may see it ({@code n***@example.com})
 * @param expiresAt     when the code stops working
 */
public record ConsoleGlobalUserPasswordResetSent(String maskedAddress, Instant expiresAt) {

	public ConsoleGlobalUserPasswordResetSent {
		Objects.requireNonNull(maskedAddress, "maskedAddress");
		Objects.requireNonNull(expiresAt, "expiresAt");
	}
}
