package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

/**
 * An invitation's link mailed (6.35.0, CU-1k5g91bu3c3): the relay took it.
 *
 * @param sentTo    the address it went to, as web-global read it (the Console named it, so it is not masked)
 * @param mailsLeft how many more times this invitation's link can be mailed
 */
public record GlobalUserInviteLinkMailed(String sentTo, int mailsLeft) {

	/** Requires the address; the count is never negative. */
	public GlobalUserInviteLinkMailed {
		Objects.requireNonNull(sentTo, "sentTo");
		if (mailsLeft < 0) {
			throw new IllegalArgumentException("mailsLeft is never negative");
		}
	}

	/** The address never in a log line. */
	@Override
	public String toString() {
		return "GlobalUserInviteLinkMailed[sentTo=<redacted>, mailsLeft=" + mailsLeft + "]";
	}
}
