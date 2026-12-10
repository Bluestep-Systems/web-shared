package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Which kind of formula ran (web's {@code FormulaKind}). */
public enum HarnessFormulaKind {

	/** A pre-save formula. */
	PRE_SAVE,

	/** A post-save formula. */
	POST_SAVE,

	/** A pre-delete formula. */
	PRE_DELETE,

	/** A field formula. */
	FIELD,

	/** A pre-edit formula. */
	PRE_EDIT,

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
	public static HarnessFormulaKind fromWire(String name) {
		for (HarnessFormulaKind value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
