package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What finishing the promotion came to (1.2.0). */
public enum HarnessPromotionFinishState {

	/** The Package is applied, the script is in MARKETPLACE mode and the promotion state is cleared. */
	FINISHED,

	/** The promotion was already finished; nothing was written. */
	ALREADY_FINISHED,

	/** Nothing was changed; the refusals say why. */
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
	public static HarnessPromotionFinishState fromWire(String name) {
		for (HarnessPromotionFinishState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
