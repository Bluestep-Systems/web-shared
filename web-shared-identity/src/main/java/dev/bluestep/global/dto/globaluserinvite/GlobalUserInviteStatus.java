package dev.bluestep.global.dto.globaluserinvite;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Where an invitation stands (6.23.0). */
public enum GlobalUserInviteStatus {

	/** Its link still makes an account. */
	PENDING,

	/** Its link made an account and is spent. */
	ACCEPTED,

	/** Its link ran out unused. */
	EXPIRED,

	/** A fleet super withdrew it unused. */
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
