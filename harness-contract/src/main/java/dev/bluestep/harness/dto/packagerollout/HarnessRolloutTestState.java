package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What testing the rollout in one tenant came to (1.5.0). */
public enum HarnessRolloutTestState {

	/** Every set that runs the package passed. */
	PASSED,

	/** The tenant, or at least one set, was refused. */
	REFUSED,

	/**
	 * A value this reader's contract does not know: what one added after 1.5.0 binds as. Never sent by web; a reader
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
	public static HarnessRolloutTestState fromWire(String name) {
		for (HarnessRolloutTestState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
