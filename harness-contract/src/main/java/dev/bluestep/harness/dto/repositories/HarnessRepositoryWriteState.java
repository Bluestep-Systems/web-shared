package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What came of a repositories write. */
public enum HarnessRepositoryWriteState {

	/** web made the change; the answer carries what it made (nothing, for a delete). */
	CHANGED,

	/**
	 * There was nothing to change: a create of a repository that already exists, an update naming its current values,
	 * a delete of a repository that is already gone. The answer carries the repository as it is (nothing, for a delete).
	 * Idempotent retries converge here.
	 */
	UNCHANGED,

	/** web refused; nothing was written, and the refusal says why. */
	REFUSED,

	/** No such schema in this namespace. Nothing was written. */
	TENANT_ABSENT,

	/** The tenant is here, but not the general repository or GitSite named. Nothing was written. */
	NOT_FOUND,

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
	public static HarnessRepositoryWriteState fromWire(String name) {
		for (HarnessRepositoryWriteState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
