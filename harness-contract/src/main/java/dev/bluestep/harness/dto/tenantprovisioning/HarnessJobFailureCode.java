package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why a provisioning job failed (1.3.0): web classifies the failure by its type, never by its text. */
public enum HarnessJobFailureCode {

	/** The copy could need more space than the database volume has free, past the reserve. */
	DISK_SPACE_SHORT,

	/** The source's PostgreSQL major version is newer than this namespace's. */
	SOURCE_DATABASE_NEWER,

	/** The source's schema carries updaters this web does not know. */
	SOURCE_SCHEMA_NEWER,

	/** The domain prefix became reserved after the submit. */
	DOMAIN_RESERVED,

	/** The host was taken after the submit. */
	DOMAIN_TAKEN,

	/** The bootstrap administrator's username was taken after the submit; web never renames it. */
	USERNAME_TAKEN,

	/** The worker stopped part way (its pod went away) and the job cannot resume; trash it and submit again. */
	INTERRUPTED,

	/** Anything else; the message names the phase and says the details are in web's log. */
	ENGINE_FAILED,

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
	public static HarnessJobFailureCode fromWire(String name) {
		for (HarnessJobFailureCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
