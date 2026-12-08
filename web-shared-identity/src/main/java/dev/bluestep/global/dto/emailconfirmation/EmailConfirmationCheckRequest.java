package dev.bluestep.global.dto.emailconfirmation;

import java.util.Objects;

import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /email-confirmations/checks} (6.37.0): the code the person typed. {@link #toString()} leaves the code
 * and the subject out.
 *
 * @param user     the account the sign-on matched
 * @param identity the linked identity it matched
 * @param code     what was typed, at most {@value #MAX_CODE} characters: web-global answers anything that is not the
 *                 code ({@link #CODE_PATTERN}) {@code CODE_INVALID} and counts the try, as the sibling code requests do
 */
public record EmailConfirmationCheckRequest(@NotNull GlobalUserKey user, @NotNull @Valid LinkedAccount identity,
		@NotNull @Size(max = MAX_CODE) String code) {

	/** The longest code accepted for checking. */
	public static final int MAX_CODE = 20;

	/** A code's shape: six digits, leading zeros kept. */
	public static final String CODE_PATTERN = "^[0-9]{6}$";

	public EmailConfirmationCheckRequest {
		Objects.requireNonNull(user, "user");
		Objects.requireNonNull(identity, "identity");
		Objects.requireNonNull(code, "code");
	}

	/** Never the code or the subject. */
	@Override
	public String toString() {
		return "EmailConfirmationCheckRequest[user=" + user + ", identity=" + identity.issuer()
				+ " (subject redacted), code=<redacted>]";
	}
}
