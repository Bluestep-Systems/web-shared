package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /global-user-invitations/read} (6.23.0): what a link's secret opens. A POST so the secret is a body,
 * never a path or a query a log could keep. Any string binds; one that is not a secret's shape opens nothing.
 *
 * @param secret the link's secret
 */
public record GlobalUserInvitationRequest(@NotNull @Size(max = MAX_SECRET) String secret) {

	/** A link's secret: 32 bytes, base64url without padding. */
	public static final String SECRET_PATTERN = "^[A-Za-z0-9_-]{43}$";

	/** The longest secret web-global reads at all. */
	public static final int MAX_SECRET = 200;

	/** Requires the secret. */
	public GlobalUserInvitationRequest {
		Objects.requireNonNull(secret, "secret");
	}

	/** The secret never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInvitationRequest[secret=<redacted>]";
	}
}
