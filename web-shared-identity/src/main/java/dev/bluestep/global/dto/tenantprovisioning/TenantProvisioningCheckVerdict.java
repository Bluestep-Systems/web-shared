package dev.bluestep.global.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** A preflight check's verdict (6.38.0), as the destination's web gave it. */
public enum TenantProvisioningCheckVerdict {

	/** Nothing stands in the way. */
	PASS,

	/** The copy would fail. */
	FAIL,

	/** The copy would run, with something worth knowing first. */
	WARN,

	/** Not measured in time; the worker's own check stays binding. */
	UNMEASURED,

	/** A value this consumer's contract does not know: what one added after 6.38.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantProvisioningCheckVerdict fromWire(String name) {
		for (TenantProvisioningCheckVerdict value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
