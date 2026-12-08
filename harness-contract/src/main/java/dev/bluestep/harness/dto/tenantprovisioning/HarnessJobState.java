package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Where a provisioning job stands (1.3.0). */
public enum HarnessJobState {

	/** Waiting for this namespace's task-web to pick it up. */
	QUEUED,

	/** A worker is running it; the phase says where. */
	RUNNING,

	/** The tenant is live. */
	FINALIZED,

	/** The job stopped; the failure says why. A failed job's half-made schema stays until it is trashed. */
	FAILED,

	/** The job was trashed: its half-made schema dropped. */
	TRASHED,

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
	public static HarnessJobState fromWire(String name) {
		for (HarnessJobState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
