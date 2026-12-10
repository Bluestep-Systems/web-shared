package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What came of setting a unit's {@code saveFlow}. */
public enum HarnessSetSaveFlowState {

	/** The unit's own {@code saveFlow} is now the one sent (or none, when the request cleared it). The answer carries the unit's settings after the write. */
	SAVED,

	/** The unit's version is not the one the request expected: someone changed the unit since the caller read it. Nothing was written; the answer carries the current settings. */
	STALE_VERSION,

	/** The value is not one web accepts (a limit out of range, a value this web does not know). Nothing was written; the refusals say why, naming no ids. */
	REFUSED,

	/** No such schema in this namespace. Nothing was written. */
	TENANT_ABSENT,

	/** The tenant is here, but not the unit named. Nothing was written. */
	NOT_FOUND,

	/**
	 * A value this reader's contract does not know: what one added after 1.4.0 binds as. Never sent by web; a
	 * reader treats it as the value not being known, and web refuses it in a request.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessSetSaveFlowState fromWire(String name) {
		for (HarnessSetSaveFlowState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
