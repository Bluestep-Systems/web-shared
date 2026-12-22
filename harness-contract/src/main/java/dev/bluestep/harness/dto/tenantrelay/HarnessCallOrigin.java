package dev.bluestep.harness.dto.tenantrelay;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Where a tenant GraphQL call came from (1.12.0): stamped by web-global when it builds the harness call, never taken
 * from its own caller, and never from the browser (which reaches only the gateway, and the gateway forwards no header of
 * its caller's). Only a holder of the harness key can send it, the same trust root that names the acting user.
 *
 * <p>web carries it on the context the document runs under, so whatever the document saves can be recorded as made
 * through it. A value web does not know fails the body's binding: {@code 400}, nothing run.</p>
 */
public enum HarnessCallOrigin {

	/** Console: a BlueStep super user or reseller super user, through the gateway and web-global. */
	CONSOLE;

	/**
	 * Binds a value from the wire by its exact name only: a number, an ordinal spelled as text, another case or an
	 * unknown name fails the binding (a {@code 400}), so a mis-encoded call never runs under a value it did not name.
	 *
	 * @param name the value's name, as the wire spells it
	 * @return the value of that name
	 * @throws IllegalArgumentException for anything else
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessCallOrigin fromWire(String name) {
		for (HarnessCallOrigin value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		throw new IllegalArgumentException("not a HarnessCallOrigin: " + name);
	}
}
