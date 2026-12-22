package dev.bluestep.harness.dto.tenantrelay;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * The type of the one operation a tenant GraphQL call runs (1.12.0), as web-global's own parse of the document found it:
 * what decided the call's step-up before it was sent. web parses the document again and refuses a call whose operation
 * is not of this type ({@code 400}), so the class web-global applied and what web executes cannot differ. A
 * {@code subscription} is never sent.
 */
public enum HarnessGraphQlOperationType {

	/** A {@code query}: reads; no step-up. */
	QUERY,

	/** A {@code mutation}: writes; an open step-up window at least, one use for the classes web-global spends. */
	MUTATION;

	/**
	 * Binds a value from the wire by its exact name only: a number, an ordinal spelled as text, another case or an
	 * unknown name fails the binding (a {@code 400}), so a mis-encoded call never runs under a value it did not name.
	 *
	 * @param name the value's name, as the wire spells it
	 * @return the value of that name
	 * @throws IllegalArgumentException for anything else
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessGraphQlOperationType fromWire(String name) {
		for (HarnessGraphQlOperationType value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		throw new IllegalArgumentException("not a HarnessGraphQlOperationType: " + name);
	}
}
