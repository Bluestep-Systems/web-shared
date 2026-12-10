package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** A stage of a save (web's {@code SaveStep}), in the order a save runs them. */
public enum HarnessSaveStep {

	/** Deleting the record. */
	DELETE_RECORD,

	/** The caller's own updates. */
	INITIAL_UPDATES,

	/** Deleting entries. */
	DELETE_ENTRIES,

	/** Field formulas. */
	FIELD_FORMULAS,

	/** Pre-save formulas. */
	PRE_SAVE_FORMULAS,

	/** Pre-delete formulas. */
	PRE_DELETE_FORMULAS,

	/** The first store. */
	FIRST_SAVE,

	/** Post-save formulas. */
	POST_SAVE_FORMULAS,

	/** The second store, after post-save formulas. */
	SECOND_SAVE,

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
	public static HarnessSaveStep fromWire(String name) {
		for (HarnessSaveStep value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
