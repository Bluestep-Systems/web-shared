package dev.bluestep.global.dto.tenantrequest;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What a requested tenant starts from (6.64.0). */
public enum TenantStartingPoint {

	/** A copy of a template's tenant. */
	TEMPLATE,

	/** The full BlueStep One, with no data or screens set up for an industry. */
	BLANK,

	/** Sign-in, Build, Guide and the UI kit, with no ready-made screens. It can be asked for, not set up yet. */
	FRAMEWORK_ONLY,

	/** The person does not know yet; BlueStep suggests where to start. */
	NOT_SURE,

	/** A value this consumer's contract does not know: what one added after 6.64.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantStartingPoint fromWire(String name) {
		for (TenantStartingPoint value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
