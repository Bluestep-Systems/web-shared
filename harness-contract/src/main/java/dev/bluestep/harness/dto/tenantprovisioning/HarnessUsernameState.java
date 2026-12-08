package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** The verdict of the username check (1.3.0). */
public enum HarnessUsernameState {

	/** The username holds to web's rule and, for a copy, no account of the source has it. */
	AVAILABLE,

	/** An account of the source other than its primary administrator has the username (case ignored, as web compares). */
	TAKEN,

	/** The check could not be made, or the username breaks web's rule; the refusals say why. */
	REFUSED,

	/**
	 * A value this reader's contract does not know: what one added after 1.3.0 binds as. Never sent by web; a reader
	 * treats it as the outcome not being known.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessUsernameState fromWire(String name) {
		for (HarnessUsernameState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
