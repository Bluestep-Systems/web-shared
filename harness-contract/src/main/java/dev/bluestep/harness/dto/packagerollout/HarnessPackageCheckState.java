package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What checking a pushed package tree came to (1.5.0). */
public enum HarnessPackageCheckState {

	/** The tree passed every check a tenant-free look can make. */
	PASSED,

	/** The check ran and found problems; the findings carry them. */
	FAILED,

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
	public static HarnessPackageCheckState fromWire(String name) {
		for (HarnessPackageCheckState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
