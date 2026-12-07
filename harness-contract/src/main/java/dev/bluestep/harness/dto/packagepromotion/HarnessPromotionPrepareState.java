package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/** The pre-flight's verdict (1.2.0). */
public enum HarnessPromotionPrepareState {

	/** Nothing blocks promotion; the proposed package.yaml, name and master head are set. Every object has an altId. */
	READY,

	/**
	 * The script or objects of its closure (the list names them) have no altId yet. Nothing else is proposed: call
	 * assign-alt-ids, then prepare again.
	 */
	ALT_IDS_MISSING,

	/** Promotion is refused; the refusals say why and the proposals are empty. */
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
	public static HarnessPromotionPrepareState fromWire(String name) {
		for (HarnessPromotionPrepareState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
