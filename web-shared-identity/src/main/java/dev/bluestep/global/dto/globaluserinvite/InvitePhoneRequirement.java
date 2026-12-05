package dev.bluestep.global.dto.globaluserinvite;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Whether an invitation kind binds a phone the invitee proves by a texted code (6.32.0, CU-1k5g91btxx4), as web-global's
 * invite policy answers it now. A reader before 6.32.0 never sees it; one that meets a value it does not know binds
 * {@link #UNKNOWN}.
 */
public enum InvitePhoneRequirement {

	/** The inviter gives a US or Canada mobile, and the invitee proves it. */
	REQUIRED,

	/**
	 * No phone is collected for now (texts are off): a create giving one is refused; the email proof and the inviter's
	 * confirmation stand alone. Can become {@link #REQUIRED} later; an invitation already made keeps what it was made
	 * with.
	 */
	NOT_COLLECTED,

	/** Never a phone for this kind (a fleet super's: single sign-on with BlueStep's own tenant instead). */
	REFUSED,

	/** A requirement this reader's contract does not know. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The requirement a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the requirement
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static InvitePhoneRequirement fromWire(String name) {
		for (InvitePhoneRequirement requirement : values()) {
			if (requirement.name().equals(name)) {
				return requirement;
			}
		}
		return UNKNOWN;
	}

	/** Whether a create gives a phone for this kind. */
	public boolean collected() {
		return this == REQUIRED;
	}
}
