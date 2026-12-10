package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why web refused a package rollout test or apply for a tenant or one of its sets (1.5.0). A refusal writes nothing. */
public enum HarnessRolloutRefusalCode {

	/** No such tenant schema in this namespace. */
	TENANT_ABSENT,

	/** The global user has no account in the tenant, so nothing can run as them. */
	ACTING_USER_UNKNOWN,

	/** The acting account may not apply schema in the tenant. */
	NOT_PERMITTED,

	/** The tenant has no manifest set of a name the request asked for. */
	SET_NOT_FOUND,

	/** No manifest set of the tenant runs the package, so there is nothing to move. */
	PACKAGE_NOT_USED,

	/** The set's plan, with the package moved, does not pass its own test. */
	TEST_FAILED,

	/** The moved plan would change more than the package's own elements and the lock: someone edited the tenant by hand. */
	DRIFTED,

	/** The moved package and another requirement on it cannot both hold. */
	VERSION_CONFLICT,

	/** The tenant, its forge or its database could not be reached; a later try may succeed. */
	UNAVAILABLE,

	/** The set was applied by someone else since it was tested; test again. */
	STALE,

	/**
	 * A value this reader's contract does not know: what one added after 1.5.0 binds as. Never sent by web; a reader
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
	public static HarnessRolloutRefusalCode fromWire(String name) {
		for (HarnessRolloutRefusalCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
