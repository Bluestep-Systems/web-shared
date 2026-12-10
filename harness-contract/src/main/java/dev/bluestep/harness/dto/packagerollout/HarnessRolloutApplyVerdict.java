package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What applying the moved package to one manifest set came to (1.4.0). */
public enum HarnessRolloutApplyVerdict {

	/** The set was applied at the new commit. */
	APPLIED,

	/** The set was applied by someone else between the test and this apply; nothing was written for it. */
	STALE,

	/** The set was not applied; the refusals say why. */
	REFUSED,

	/**
	 * A value this reader's contract does not know: what one added after 1.4.0 binds as. Never sent by web; a reader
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
	public static HarnessRolloutApplyVerdict fromWire(String name) {
		for (HarnessRolloutApplyVerdict value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
