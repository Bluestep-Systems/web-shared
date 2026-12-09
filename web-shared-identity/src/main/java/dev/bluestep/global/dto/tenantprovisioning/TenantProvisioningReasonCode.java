package dev.bluestep.global.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why something about a create or copy cannot be done, or what went wrong with one (6.38.0), for the Console to branch on; {@link TenantProvisioningReason} carries the sentence to show. */
public enum TenantProvisioningReasonCode {

	/** The namespace's web does not answer, or does not offer the harness's 1.3.0 yet. */
	NAMESPACE_UNAVAILABLE,

	/** No tenant has that id, or web-global knows no namespace for it. */
	SOURCE_NOT_FOUND,

	/** The source's web does not offer the harness's 1.3.0 yet, so its units cannot be listed. */
	SOURCE_NAMESPACE_UNAVAILABLE,

	/** The source's PostgreSQL major version is newer than the destination's. */
	SOURCE_DATABASE_NEWER,

	/** The source's schema carries updaters the destination's web does not know. */
	SOURCE_SCHEMA_NEWER,

	/** The source's database cannot be reached from the destination. */
	SOURCE_UNREACHABLE,

	/** The destination's web cannot build from the template. */
	TEMPLATE_UNAVAILABLE,

	/** The domain prefix is out of shape. */
	DOMAIN_INVALID,

	/** The domain prefix is reserved. */
	DOMAIN_RESERVED,

	/** The host is already in use. */
	DOMAIN_TAKEN,

	/** The suffix is neither the reseller's domain nor the namespace's default. */
	DOMAIN_SUFFIX_NOT_ALLOWED,

	/** The bootstrap administrator's username breaks web's username rule. */
	USERNAME_INVALID,

	/** The bootstrap administrator's username is taken in the source. */
	USERNAME_TAKEN,

	/** An open invitation is already bound to the first administrator's address. */
	INVITEE_INVITE_EXISTS,

	/** The first administrator's address belongs to a switched-off account. */
	INVITEE_ACCOUNT_DISABLED,

	/** No reseller has that key. */
	RESELLER_NOT_FOUND,

	/** A selected unit is not a unit of the source. */
	UNITS_UNKNOWN,

	/** The destination's database volume does not have the room. */
	DISK_SPACE_SHORT,

	/** The new tenant's reserved key is already in use in the destination. */
	TENANT_KEY_IN_USE,

	/** The job stopped part way and cannot resume: trash it and submit again. */
	INTERRUPTED,

	/** The engine failed; the sentence names the phase. */
	ENGINE_FAILED,

	/** The namespace no longer knows a job it accepted. */
	JOB_LOST,

	/** web-global could not get the namespace to confirm the submit within a day. */
	SUBMIT_UNCONFIRMED,

	/** The tenant is live, but web-global could not invite or grant its first administrator within a day. */
	FOLLOW_UP_FAILED,

	/** A finalized job left forge repositories unforked (a warning). */
	FORGE_FORKS_LEFT,

	/** A value this consumer's contract does not know: what one added after 6.38.0 binds as. Never sent by web-global. */
	UNKNOWN;

	/**
	 * The constant a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static TenantProvisioningReasonCode fromWire(String name) {
		for (TenantProvisioningReasonCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
