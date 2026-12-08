package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** The verdict of a submit (1.3.0). */
public enum HarnessSubmitState {

	/** A new job was queued under the request id. */
	ACCEPTED,

	/** The request id is already a job made from the same body; nothing new was queued. The job is answered as it stands. */
	ALREADY_ACCEPTED,

	/** Nothing was queued; the refusals say why. */
	REFUSED,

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
	public static HarnessSubmitState fromWire(String name) {
		for (HarnessSubmitState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
