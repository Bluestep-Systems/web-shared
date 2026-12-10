package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** How one formula run ended (web's {@code FormulaOutcome}). */
public enum HarnessFormulaOutcome {

	/** It ran. */
	OK,

	/** It refused the save. */
	REFUSED,

	/** It failed with an error. */
	FAILED,

	/** It was disabled, and did not run. */
	SKIPPED,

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
	public static HarnessFormulaOutcome fromWire(String name) {
		for (HarnessFormulaOutcome value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
