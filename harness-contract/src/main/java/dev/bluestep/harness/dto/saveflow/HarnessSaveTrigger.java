package dev.bluestep.harness.dto.saveflow;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What started a save (web's {@code SaveTrigger}), as the history records it. */
public enum HarnessSaveTrigger {

	/** A legacy page: the session was opened with a page context. */
	LEGACY_PAGE,

	/** A GraphQL request. */
	GRAPHQL,

	/** An MCP tool call. */
	MCP,

	/** An on-demand formula run by the scheduler. */
	ON_DEMAND_FORMULA,

	/** A scheduled formula run by the scheduler. */
	SCHEDULED_FORMULA,

	/** An endpoint script (BSJS or RelateScript) run for a request. */
	ENDPOINT_SCRIPT,

	/** A data import. */
	IMPORT,

	/**
	 * web could not tell what started the save (web's {@code SaveTrigger.UNKNOWN}, the same name). Unlike the other
	 * enums' {@code UNKNOWN}, web sends it, and takes it as a list filter (saves whose trigger was not told).
	 */
	UNKNOWN,

	/**
	 * A trigger this reader's contract does not know: what one added after 1.4.0 binds as. Never sent by web, and a
	 * request carrying it fails validation. Distinct from {@link #UNKNOWN}, which is web's own value.
	 */
	UNRECOGNIZED;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNRECOGNIZED}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessSaveTrigger fromWire(String name) {
		for (HarnessSaveTrigger value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNRECOGNIZED;
	}
}
