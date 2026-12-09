package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** The verdict of a trash (1.3.0). */
public enum HarnessTrashState {

	/** The job is trashed (now or before: a repeat answers TRASHED again and drops nothing twice). */
	TRASHED,

	/** Nothing was dropped; the refusals say why. */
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
	public static HarnessTrashState fromWire(String name) {
		for (HarnessTrashState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
