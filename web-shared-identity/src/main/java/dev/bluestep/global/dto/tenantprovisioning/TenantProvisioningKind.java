package dev.bluestep.global.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What a provisioning job makes (6.38.0). web-global decides it from the request: no source is {@code TEMPLATE}; a source with no units, or with every unit of the source, is {@code WHOLE_COPY}; otherwise {@code SELECTIVE_COPY}. */
public enum TenantProvisioningKind {

	/** A new tenant from web's template. */
	TEMPLATE,

	/** A copy of every unit of the source. */
	WHOLE_COPY,

	/** A copy of the named units of the source. */
	SELECTIVE_COPY,

	/** A value this consumer's contract does not know: what one added after 6.38.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantProvisioningKind fromWire(String name) {
		for (TenantProvisioningKind value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
