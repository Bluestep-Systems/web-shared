package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** A preflight check's verdict (1.3.0). */
public enum HarnessCheckVerdict {

	/** Nothing stands in the way. */
	PASS,

	/** The copy would fail; the preflight is BLOCKED. */
	FAIL,

	/** The copy would run, with something worth knowing first. */
	WARN,

	/** web could not measure in its time budget; the worker's own check stays binding. */
	UNMEASURED,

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
	public static HarnessCheckVerdict fromWire(String name) {
		for (HarnessCheckVerdict value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
