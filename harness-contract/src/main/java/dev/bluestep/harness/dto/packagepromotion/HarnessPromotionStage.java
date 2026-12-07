package dev.bluestep.harness.dto.packagepromotion;

import com.fasterxml.jackson.annotation.JsonCreator;

/** Where a promotion stands, worked out from stored state (1.2.0). */
public enum HarnessPromotionStage {

	/** No such tenant schema in this namespace: the wrong namespace, or a tenant mid-move. */
	TENANT_ABSENT,

	/** The tenant is here and holds no script of that reference. */
	SCRIPT_ABSENT,

	/** Nothing of the promotion is stored. */
	NOT_STARTED,

	/** The script is frozen; nothing is committed yet. */
	FROZEN,

	/** The reviewed package.yaml is committed to the origin repo's master. */
	COMMITTED,

	/** The repository is in the marketplace; the tenant has not applied it yet. */
	ADOPTED,

	/** The Package is applied and the script is in MARKETPLACE mode. */
	FINISHED,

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
	public static HarnessPromotionStage fromWire(String name) {
		for (HarnessPromotionStage value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
