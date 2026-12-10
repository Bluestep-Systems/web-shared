package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * One kind of thing a save's history records (web's {@code SaveFlowConfig.Track}). On the wire as the spelling the
 * unit's config stores ({@code "steps"}, {@code "entryJoins"}), as web's own {@code saveFlow} JSON and
 * {@code effectiveSaveFlow} carry it, not the constant name.
 */
public enum HarnessSaveFlowTrack {

	/** The save's own stages, in order. */
	STEPS("steps"),

	/** Each formula that ran, and on which of the save's entries. */
	FORMULAS("formulas"),

	/** How long each stage and formula took. */
	TIMINGS("timings"),

	/** Each entry that joined the save, and what brought it in. */
	ENTRY_JOINS("entryJoins"),

	/** On-demand formula runs the save queued. */
	ON_DEMAND("onDemand"),

	/** The names, never the values, of the fields a save changed. */
	CHANGED_FIELDS("changedFields"),

	/** The text of the refusal a formula wrote (off unless set: it may carry personal data). */
	REFUSAL_MESSAGES("refusalMessages"),

	/**
	 * A spelling this reader's contract does not know: what one added after 1.4.0 binds as. Never sent by web; web
	 * refuses it in a request ({@link HarnessSetSaveFlowState#REFUSED}).
	 */
	UNKNOWN("");

	private final String wire;

	HarnessSaveFlowTrack(String wire) {
		this.wire = wire;
	}

	/**
	 * The stored spelling, which is the wire value.
	 *
	 * @return the spelling; empty for {@link #UNKNOWN}
	 */
	@JsonValue
	public String wire() {
		return wire;
	}

	/**
	 * Binds a stored spelling exactly, anything else as {@link #UNKNOWN}.
	 *
	 * @param spelling the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessSaveFlowTrack fromWire(String spelling) {
		for (HarnessSaveFlowTrack value : values()) {
			if (value != UNKNOWN && value.wire.equals(spelling)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
