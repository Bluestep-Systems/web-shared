package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Why web refused a package-promotion operation (1.2.0). A refused or failed operation writes nothing (assigning altIds is atomic). */
public enum HarnessPromotionRefusalCode {

	/** No such tenant schema in this namespace. */
	TENANT_ABSENT,

	/** The global user has no account in the tenant, so nothing can run as them. */
	ACTING_USER_UNKNOWN,

	/** The acting account may not do this: a frozen script is changed only by a fleet super (R-80). */
	NOT_PERMITTED,

	/** The script reference names no script in the tenant. */
	SCRIPT_NOT_FOUND,

	/** The script has no published version (R-86): a user error, publish it first. */
	UNPUBLISHED,

	/** Objects in the promotion closure still lack an altId (R-82); assignAltIds writes them. */
	OBJECTS_MISSING_ALT_IDS,

	/** The reviewed package.yaml does not parse or does not describe this script. */
	PACKAGE_YAML_INVALID,

	/** The package did not pass its test against the reviewed package.yaml. */
	TEST_FAILED,

	/** The origin repo's master is not at the expected head; prepare and review again. */
	MASTER_HEAD_MOVED,

	/** Nothing is committed for this promotion yet, or the commit given is not the committed one. */
	NOT_COMMITTED,

	/** The marketplace already has a repository of that name. */
	NAME_TAKEN,

	/**
	 * A value this reader's contract does not know: what one added after 1.2.0 binds as. Never sent by web; a reader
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
	public static HarnessPromotionRefusalCode fromWire(String name) {
		for (HarnessPromotionRefusalCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
