package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What a provisioning job makes (1.3.0). */
public enum HarnessProvisioningKind {

	/** A new tenant from web's template: no source. */
	TEMPLATE,

	/** A copy of every unit of the source. */
	WHOLE_COPY,

	/** A copy of the named units of the source. */
	SELECTIVE_COPY,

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
	public static HarnessProvisioningKind fromWire(String name) {
		for (HarnessProvisioningKind value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
