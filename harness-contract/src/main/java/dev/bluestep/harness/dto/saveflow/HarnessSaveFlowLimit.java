package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Which save flow limit a save passed (web's {@code LimitKind}). */
public enum HarnessSaveFlowLimit {

	/** The most entries formulas may create in one save. */
	MAX_NEW_ENTRIES,

	/** The deepest a formula chain may reach. */
	MAX_CHAIN_DEPTH,

	/** The longest a BSJS formula may run. */
	FORMULA_TIMEOUT_MS,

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
	public static HarnessSaveFlowLimit fromWire(String name) {
		for (HarnessSaveFlowLimit value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
