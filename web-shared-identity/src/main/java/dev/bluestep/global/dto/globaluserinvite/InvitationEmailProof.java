package dev.bluestep.global.dto.globaluserinvite;

import com.fasterxml.jackson.annotation.JsonCreator;

/** How an invitee proved the invitation's bound address (6.30.0, CU-1k5g91btxjk). */
public enum InvitationEmailProof {

	/** Single sign-on whose verified address is the bound one. */
	SINGLE_SIGN_ON,

	/** A code mailed to the bound address, typed back. */
	MAILED_CODE,

	/** A proof this reader's contract does not know. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The proof a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the proof
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static InvitationEmailProof fromWire(String name) {
		for (InvitationEmailProof proof : values()) {
			if (proof.name().equals(name)) {
				return proof;
			}
		}
		return UNKNOWN;
	}
}
