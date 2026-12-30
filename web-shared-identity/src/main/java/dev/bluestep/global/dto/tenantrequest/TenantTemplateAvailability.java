package dev.bluestep.global.dto.tenantrequest;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Whether a template can be asked for (6.64.0). */
public enum TenantTemplateAvailability {

	/** It has a tenant to copy. */
	AVAILABLE,

	/** It has none yet. */
	COMING_SOON,

	/** A value this consumer's contract does not know: what one added after 6.64.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantTemplateAvailability fromWire(String name) {
		for (TenantTemplateAvailability value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
