package dev.bluestep.harness.dto.packagerollout;

import com.fasterxml.jackson.annotation.JsonCreator;

/** How a consumer states the version of a package it takes (1.5.0). */
public enum HarnessRequirementKind {

	/** Follows a branch's head. */
	BRANCH,

	/** Takes the newest tag within a version range. */
	RANGE,

	/** Pinned to one commit; a push never affects it. */
	COMMIT,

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
	public static HarnessRequirementKind fromWire(String name) {
		for (HarnessRequirementKind value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
