package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What applying the rollout in one tenant came to (1.5.0). The sets are applied one after another. */
public enum HarnessRolloutApplyState {

	/** Every set that runs the package was applied. */
	APPLIED,

	/** At least one set was applied and at least one was not: the tenant is between two commits. */
	INCOMPLETE,

	/** Nothing was applied: the tenant was refused, or no set could be applied. */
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
	public static HarnessRolloutApplyState fromWire(String name) {
		for (HarnessRolloutApplyState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
