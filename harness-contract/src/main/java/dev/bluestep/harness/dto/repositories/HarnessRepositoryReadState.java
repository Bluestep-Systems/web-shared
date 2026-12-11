package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What web found for a repositories read. Which states an operation sends is on its answer's record. */
public enum HarnessRepositoryReadState {

	/** The tenant is here and so is what was asked for; the answer carries it. */
	FOUND,

	/** No such schema in this namespace: the wrong namespace, or a tenant mid-move. Nothing else is said. */
	TENANT_ABSENT,

	/**
	 * The tenant is here, but not the repository, ref or file named (or the id is not one web's own listing of this
	 * tenant would carry, or the repository is empty). One state for every reason, so the answer is no oracle.
	 */
	NOT_FOUND,

	/** The forge could not be asked, or did not answer; a later try may succeed. Console's {@code forge-unavailable}. */
	FORGE_UNAVAILABLE,

	/** A list's cursor is not one web issued for this kind and search. Console's {@code invalid-request} on {@code after}. */
	CURSOR_INVALID,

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
	public static HarnessRepositoryReadState fromWire(String name) {
		for (HarnessRepositoryReadState value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
