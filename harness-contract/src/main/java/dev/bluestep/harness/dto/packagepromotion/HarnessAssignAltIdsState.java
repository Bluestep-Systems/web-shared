package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * What assigning altIds came to (1.2.0). Assignment is atomic: every missing altId is written in one tenant
 * transaction, or none is.
 */
public enum HarnessAssignAltIdsState {

	/** The missing altIds were written; the answer lists them. */
	ASSIGNED,

	/** Every object already had an altId; nothing was written. A repeated call answers this. */
	NOTHING_MISSING,

	/** Nothing was written, for the refusals' reasons. */
	REFUSED,

	/**
	 * A state this reader's contract does not know: what one added after 1.2.0 binds as. Never sent by web; a reader
	 * treats it as the assignment not being known to have happened.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the state
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessAssignAltIdsState fromWire(String name) {
		for (HarnessAssignAltIdsState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
