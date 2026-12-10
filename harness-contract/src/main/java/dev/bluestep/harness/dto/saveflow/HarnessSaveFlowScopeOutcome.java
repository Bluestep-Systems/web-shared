package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * How a save ended, as far as deciding whether to keep its history is concerned (web's
 * {@code SaveFlowConfig.Outcome}, the values of {@code saveFlow.scope.outcomes}). On the wire as the config stores
 * it ({@code "refused"}), not the constant name. Not {@link HarnessSaveOutcome}, which is how a recorded save ended.
 */
public enum HarnessSaveFlowScopeOutcome {

	/** A formula or a limit refused the save, and it rolled back. */
	REFUSED("refused"),

	/** The save failed with an error and rolled back. */
	FAILED("failed"),

	/** The save landed but took longer than the scope's {@code slowMs}. */
	SLOW("slow"),

	/**
	 * A spelling this reader's contract does not know: what one added after 1.4.0 binds as. Never sent by web; web
	 * refuses it in a request ({@link HarnessSetSaveFlowState#REFUSED}).
	 */
	UNKNOWN("");

	private final String wire;

	HarnessSaveFlowScopeOutcome(String wire) {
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
	public static HarnessSaveFlowScopeOutcome fromWire(String spelling) {
		for (HarnessSaveFlowScopeOutcome value : values()) {
			if (value != UNKNOWN && value.wire.equals(spelling)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
