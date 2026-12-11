package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Where a tenant's repository lives on the forge, and what it holds: one Console segment each. web derives the forge
 * org from the tenant and the kind; no caller names it.
 */
public enum HarnessRepositoryKind {

	/** A tenant-managed general repository, in the tenant's {@code <schema>-general} org. */
	GENERAL,

	/** A script's repository, {@code <classid>___<seqnum>}, in the tenant's {@code <schema>-system} org. */
	SCRIPT,

	/** A knowledge base's repository, {@code kb-<name>}, in the tenant's {@code <schema>-system} org. */
	KNOWLEDGE_BASE,

	/** A custom component's repository, in the tenant's {@code <schema>-component} org. */
	COMPONENT,

	/** The schema's applied history, the one repository {@code history} of the tenant's {@code <schema>-schema} org. */
	SCHEMA_HISTORY,

	/**
	 * A value this reader's contract does not know: what one added after the repositories wire's first version binds
	 * as. Never sent by web; a reader treats it as the value not being known, and web refuses it in a request.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessRepositoryKind fromWire(String name) {
		for (HarnessRepositoryKind value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
