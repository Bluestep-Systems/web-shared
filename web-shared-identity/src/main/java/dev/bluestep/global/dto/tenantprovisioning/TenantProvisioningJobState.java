package dev.bluestep.global.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Where a provisioning request stands (6.38.0), as web-global's registry holds it. */
public enum TenantProvisioningJobState {

	/** Saved, and sent (or being resent) to the destination; not yet confirmed. */
	SUBMITTING,

	/** The destination accepted it; no worker has taken it yet. A job here more than five minutes suggests the namespace runs no task-web. */
	QUEUED,

	/** A worker is running it. */
	RUNNING,

	/** The tenant is live; the first administrator's invitation or grant is under way. */
	FINALIZED,

	/** The tenant is live, and its first administrator invited or granted (or that failed: see the administrator). */
	DONE,

	/** The destination refused it after the step-up was spent; nothing was made. */
	REFUSED,

	/** The job failed; the failure says why. Its half-made schema stays until it is trashed. */
	FAILED,

	/** A trash was asked for and is under way. */
	TRASHING,

	/** Trashed: its half-made schema dropped. */
	TRASHED,

	/** A value this consumer's contract does not know: what one added after 6.38.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantProvisioningJobState fromWire(String name) {
		for (TenantProvisioningJobState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
