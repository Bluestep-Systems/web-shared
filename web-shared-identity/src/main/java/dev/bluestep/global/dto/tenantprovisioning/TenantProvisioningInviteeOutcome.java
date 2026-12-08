package dev.bluestep.global.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What web-global will do for the first administrator's address when the tenant is ready (6.38.0). */
public enum TenantProvisioningInviteeOutcome {

	/** No account has the address: a GI0 invitation, bound to it, mailed when the tenant is ready. */
	INVITE,

	/** An enabled account has the address: it is granted access and administrator directly, and mailed a notice. */
	GRANT,

	/** Neither: the reason says why ({@code INVITEE_INVITE_EXISTS}, {@code INVITEE_ACCOUNT_DISABLED}). */
	REFUSED,

	/** A value this consumer's contract does not know: what one added after 6.38.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantProvisioningInviteeOutcome fromWire(String name) {
		for (TenantProvisioningInviteeOutcome value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
