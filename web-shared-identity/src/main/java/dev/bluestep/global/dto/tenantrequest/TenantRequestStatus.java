package dev.bluestep.global.dto.tenantrequest;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Where a tenant request stands (6.64.0). */
public enum TenantRequestStatus {

	/** Asked for; nobody has acted on it yet, or its last provisioning job made nothing. */
	REQUESTED,

	/** A true super started its tenant: the job is running, or the tenant is there and the person has no access yet. */
	SETTING_UP,

	/** The tenant exists and the person who asked has access to it. */
	ACTIVE,

	/** A true super declined it. */
	DECLINED,

	/** The person who asked took it back. */
	WITHDRAWN,

	/** A value this consumer's contract does not know: what one added after 6.64.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantRequestStatus fromWire(String name) {
		for (TenantRequestStatus value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
