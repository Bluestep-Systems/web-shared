package dev.bluestep.global.dto.emailconfirmation;

import java.util.Objects;

import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * {@code POST /email-confirmations} (6.37.0): mail a confirmation code to {@code user}'s own address, ending any code
 * mailed before.
 *
 * @param user     the account the sign-on matched
 * @param identity the linked identity it matched, exactly as the ID token carried it
 */
public record EmailConfirmationRequest(@NotNull GlobalUserKey user, @NotNull @Valid LinkedAccount identity) {

	public EmailConfirmationRequest {
		Objects.requireNonNull(user, "user");
		Objects.requireNonNull(identity, "identity");
	}

	/** Never the identity's subject. */
	@Override
	public String toString() {
		return "EmailConfirmationRequest[user=" + user + ", identity=" + identity.issuer() + " (subject redacted)]";
	}
}
