package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What web found for a save flow read: the tenant, and the unit or history it names. */
public enum HarnessSaveFlowReadState {

	/** The tenant is here and so is what was asked for; the answer carries it. */
	FOUND,

	/** No such schema in this namespace: the wrong namespace, or a tenant mid-move. Nothing else is said. */
	TENANT_ABSENT,

	/** The tenant is here, but not the unit or history named (or the id names no unit or history of this tenant). One state for every reason, so the answer is no oracle. */
	NOT_FOUND,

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
	public static HarnessSaveFlowReadState fromWire(String name) {
		for (HarnessSaveFlowReadState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
