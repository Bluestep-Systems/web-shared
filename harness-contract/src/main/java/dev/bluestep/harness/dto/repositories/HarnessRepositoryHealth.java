package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * How a repository and the tenant's records agree. Report only: web repairs nothing. Console counts every value but
 * {@link #OK} as needing attention.
 */
public enum HarnessRepositoryHealth {

	/** The repository and its record agree (or, for a general repository, it exists). */
	OK,

	/** A repository no record uses: a deleted script's, an unregistered {@code kb-}, a removed component's leftover. */
	ORPHAN,

	/**
	 * A record whose repository the forge does not have. For a script, only publish mode {@code GIT} counts: every
	 * other publish mirrors to the forge on a best-effort basis, so a never-published script simply has none.
	 */
	MISSING,

	/**
	 * A GitSite deploys from {@code forge:<name>} and no general repository of that name exists. The row is the
	 * missing general repository; its {@code gitSites} name the sites. Console's {@code BROKEN_CUSTOM_APP}.
	 */
	BROKEN_GITSITE,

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
	public static HarnessRepositoryHealth fromWire(String name) {
		for (HarnessRepositoryHealth value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
