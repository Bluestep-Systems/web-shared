package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why web refused a tenant-provisioning operation (1.3.0). A refused operation writes nothing. */
public enum HarnessProvisioningRefusalCode {

	/** A body field or query parameter out of shape; the message names it. */
	INVALID_REQUEST,

	/** No namespace of this fleet holds the source tenant. */
	SOURCE_ABSENT,

	/** The source tenant lives in another namespace than the one asked; ask the source's own web. */
	SOURCE_NOT_HERE,

	/** A selected unit is not a unit (classid 111000) of the source. */
	UNITS_UNKNOWN,

	/** This web cannot build a tenant from the template. */
	TEMPLATE_UNAVAILABLE,

	/** The reseller key names no reseller. */
	RESELLER_UNKNOWN,

	/** The domain suffix is neither the reseller's default domain nor this namespace's default. */
	DOMAIN_SUFFIX_NOT_ALLOWED,

	/** The domain prefix is on the reserved list. */
	DOMAIN_RESERVED,

	/** The host (prefix and suffix) is already in use, or web could not tell whether it is (it fails closed). */
	DOMAIN_TAKEN,

	/** The username does not hold to web's username rule. */
	USERNAME_INVALID,

	/** The bootstrap administrator's username is taken; web never renames it. */
	USERNAME_TAKEN,

	/** The source's PostgreSQL major version is newer than this namespace's. */
	SOURCE_DATABASE_NEWER,

	/** The source's schema carries updaters this web does not know. */
	SOURCE_SCHEMA_NEWER,

	/** The tenant key web-global reserved already has a schema, or an association, that is not this request's job. */
	TENANT_KEY_IN_USE,

	/** The request id is already a job, made from a different body. */
	REQUEST_ID_CONFLICT,

	/** No job with that request id in this namespace. */
	JOB_ABSENT,

	/** Trash refused: the job is running, and its heartbeat is younger than 15 minutes. */
	JOB_RUNNING,

	/** Trash refused: the tenant is live (finalized). */
	JOB_FINALIZED,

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
	public static HarnessProvisioningRefusalCode fromWire(String name) {
		for (HarnessProvisioningRefusalCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
