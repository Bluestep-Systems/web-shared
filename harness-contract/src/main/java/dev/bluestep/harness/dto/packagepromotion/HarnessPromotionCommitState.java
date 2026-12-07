package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What committing the reviewed package.yaml came to (1.2.0). */
public enum HarnessPromotionCommitState {

	/** The script is frozen and the reviewed package.yaml is now master's head; the commit is set. */
	COMMITTED,

	/** The same package.yaml was already committed; nothing was written and the commit is the existing one. */
	ALREADY_COMMITTED,

	/** Nothing was committed; the refusals say why. */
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
	public static HarnessPromotionCommitState fromWire(String name) {
		for (HarnessPromotionCommitState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
