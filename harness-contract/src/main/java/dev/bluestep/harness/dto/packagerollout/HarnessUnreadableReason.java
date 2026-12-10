package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why web could not read what a tenant or one of its sets runs (1.5.0). A gateway that cannot read a consumer fails closed. */
public enum HarnessUnreadableReason {

	/** The tenant's schema or database could not be read at all. */
	TENANT_UNREADABLE,

	/** The tenant's record of applies could not be read. */
	SCHEMA_UPDATE_UNREADABLE,

	/** The set's schema history could not be read from its forge. */
	HISTORY_UNREADABLE,

	/** The set's recorded manifest did not parse, so what it takes is not known. */
	MANIFEST_UNREADABLE,

	/** Its latest apply took a package but recorded no lock, so its closure is unknown; re-applying the set writes one. */
	PRE_LOCK,

	/**
	 * A value this reader's contract does not know: what one added after 1.5.0 binds as. Never sent by web; a reader
	 * treats it as the consumer being unreadable.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessUnreadableReason fromWire(String name) {
		for (HarnessUnreadableReason value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
