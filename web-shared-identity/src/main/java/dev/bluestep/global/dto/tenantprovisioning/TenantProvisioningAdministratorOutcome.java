package dev.bluestep.global.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What became of the new tenant's first administrator (6.38.0). */
public enum TenantProvisioningAdministratorOutcome {

	/** Nothing yet: the tenant is not live. */
	PENDING,

	/** Invited; the link was mailed. */
	INVITED,

	/** Invited, but the link's mail did not go: the creator sends a new link from the invitation. */
	INVITED_LINK_NOT_MAILED,

	/** An existing account was granted access and administrator, and mailed a notice. */
	GRANTED,

	/** Neither could be done within a day ({@code FOLLOW_UP_FAILED}). */
	FAILED,

	/** A value this consumer's contract does not know: what one added after 6.38.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantProvisioningAdministratorOutcome fromWire(String name) {
		for (TenantProvisioningAdministratorOutcome value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
