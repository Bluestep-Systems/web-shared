package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What testing the reviewed package.yaml came to (1.2.0). */
public enum HarnessPromotionTestState {

	/** The package applies in the origin org against the reviewed package.yaml. */
	PASSED,

	/** The test ran and found problems; the refusals carry them. */
	FAILED,

	/** The test could not run; the refusals say why. */
	REFUSED,

	/**
	 * A value this reader's contract does not know: what one added after 1.2.0 binds as. Never sent by web; a reader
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
	public static HarnessPromotionTestState fromWire(String name) {
		for (HarnessPromotionTestState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
