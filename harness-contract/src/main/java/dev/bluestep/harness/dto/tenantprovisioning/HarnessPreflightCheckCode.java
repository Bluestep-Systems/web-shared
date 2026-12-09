package dev.bluestep.harness.dto.tenantprovisioning;

import com.fasterxml.jackson.annotation.JsonCreator;

/** One preflight check (1.3.0), in the order the preflight lists them. */
public enum HarnessPreflightCheckCode {

	/** FAIL: no namespace holds the source, or its database cannot be reached. */
	SOURCE_REACHABLE,

	/** FAIL: the source's PostgreSQL major version is newer than this namespace's. */
	SOURCE_DATABASE_VERSION,

	/** FAIL: the source's schema carries updaters this web does not know. */
	SOURCE_SCHEMA_VERSION,

	/** FAIL: the copy could need more space than the database volume has free, past the reserve. UNMEASURED when web could not measure in time. */
	DISK_SPACE,

	/** WARN: the source's database is not this namespace's, so a selective copy goes through postgres_fdw and is much slower. */
	CROSS_NAMESPACE,

	/** WARN: the copy carries large files across databases; the check lists them. */
	LARGE_FILES,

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
	public static HarnessPreflightCheckCode fromWire(String name) {
		for (HarnessPreflightCheckCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
