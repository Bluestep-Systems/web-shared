package dev.bluestep.global.dto.globaluserinvite;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Where an invitation stands (6.23.0; 6.30.0 adds the two proofs and the confirmation, CU-1k5g91btxjk).
 *
 * <p>A bound invitation (6.30.0) moves {@link #PENDING}, then {@link #EMAIL_PROVEN} or {@link #PHONE_PROVEN}, then
 * {@link #AWAITING_CONFIRMATION} (both proofs done, the account made and switched off), then {@link #CONFIRMED}; or ends
 * {@link #EXPIRED}, {@link #REVOKED} or {@link #LOCKED}. {@link #ACCEPTED} is a 6.23.0 invitation whose link made its
 * account, history only. A reader before 6.30.0 binds the new values as {@link #UNKNOWN}.</p>
 */
public enum GlobalUserInviteStatus {

	/** Nothing proven yet: its link still works. */
	PENDING,

	/** 6.30.0: the invitee proved the email; the phone is still to come. */
	EMAIL_PROVEN,

	/** 6.30.0: the invitee proved the phone; the email is still to come. */
	PHONE_PROVEN,

	/**
	 * 6.30.0: every proof the invitation needs is done; the account exists, switched off, until it is confirmed or the
	 * invitation's expiry removes it.
	 */
	AWAITING_CONFIRMATION,

	/** 6.30.0: confirmed; the account is on. */
	CONFIRMED,

	/** A 6.23.0 invitation whose link made its account and is spent (history only; no bound invitation reaches it). */
	ACCEPTED,

	/** Its time ran out; if it was waiting for confirmation, its switched-off account was removed. */
	EXPIRED,

	/** It was withdrawn; if it was waiting for confirmation, its switched-off account was removed. */
	REVOKED,

	/** Too many wrong codes were entered against it: its link makes nothing. */
	LOCKED,

	/** A status this reader's contract does not know. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The status a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the status
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static GlobalUserInviteStatus fromWire(String name) {
		for (GlobalUserInviteStatus status : values()) {
			if (status.name().equals(name)) {
				return status;
			}
		}
		return UNKNOWN;
	}
}
