package dev.bluestep.global.dto.consoleglobaluser;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * One way a global user can still sign in somewhere, as an unlink answers it (6.22.0, CU-1k5g91bqj9m; ruling
 * 2026-11-23 "Password counts"), so the Console can warn about what the person is left with.
 *
 * <p>Forward binding: a kind a newer web-global adds binds as {@link #UNKNOWN}.</p>
 */
public enum SignInMethod {
	/** At least one other linked identity remains: the gateway's single sign-on still signs them in. */
	LINKED,
	/**
	 * A one-way (Argon2id) password is stored: it signs them in at web, and at the gateway only where its password
	 * sign-in is on (it is SSO-only today).
	 */
	PASSWORD,
	/**
	 * A reversible (legacy) password is stored: web still checks it, the gateway never does (LEGACY_CREDENTIAL). The
	 * person can sign in at web and change it there.
	 */
	LEGACY_PASSWORD,
	/** A kind this consumer's contract does not know. Never sent by web-global. */
	UNKNOWN;

	/** The kind a wire value names, by exact constant name; anything else is {@link #UNKNOWN}. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static SignInMethod fromWire(String name) {
		for (SignInMethod method : values()) {
			if (method.name().equals(name)) {
				return method;
			}
		}
		return UNKNOWN;
	}
}
