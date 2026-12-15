package dev.bluestep.harness.dto.repositories;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Whom the acting global user writes as in Console, for the audit. The gateway refuses everyone else (a tenant
 * administrator among them) before a write reaches web, so no other role travels.
 */
public enum HarnessRepositoryActorRole {

	/** A BlueStep super user: any tenant. */
	SUPER,

	/**
	 * A reseller super user: only their own reseller's tenants (a super whose reseller is the tenant's), as web-global's
	 * {@code global_user_scope} holds them. A reseller user who is not a super never reaches web.
	 */
	RESELLER,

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
	public static HarnessRepositoryActorRole fromWire(String name) {
		for (HarnessRepositoryActorRole value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
