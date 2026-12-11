package dev.bluestep.rollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why a namespace's web gave the consumer scan no usable answer (6.42.0). Whatever the reason, it is not known who in
 * that namespace runs the package, so a caller that needs the whole answer fails closed (R-108).
 */
public enum UnreadableNamespaceReason {

	/** Its web does not offer harness 1.5.0: an image older than the package rollout. */
	NOT_OFFERED,

	/** Its web could not be reached, refused web-global's key, or answered an error. */
	UNREACHABLE,

	/** Its web did not answer within the scan's deadline. */
	DEADLINE,

	/** Its web answered outside the contract (a body that does not bind or validate, or names another package). */
	INVALID_ANSWER,

	/** A value this reader does not know: what one added later binds as. Never sent; a reader treats it as unreadable. */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static UnreadableNamespaceReason fromWire(String name) {
		for (UnreadableNamespaceReason value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
