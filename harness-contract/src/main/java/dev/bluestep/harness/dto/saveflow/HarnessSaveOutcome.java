package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** How a save ended (web's {@code SaveOutcome}). */
public enum HarnessSaveOutcome {

	/** It landed. */
	COMMITTED,

	/** A formula or a save flow limit refused it, and it rolled back. */
	REFUSED,

	/** It failed with an error, and rolled back. */
	FAILED,

	/** It landed in a transaction around it that was then rolled back. */
	ROLLED_BACK,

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
	public static HarnessSaveOutcome fromWire(String name) {
		for (HarnessSaveOutcome value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
