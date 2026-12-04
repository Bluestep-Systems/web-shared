package dev.bluestep.harness.dto.organizationadministrator;

import com.fasterxml.jackson.annotation.JsonCreator;

/** What web did with an organization-administrator grant (1.1.0). */
public enum HarnessAdministratorGrantState {

	/** The account was not an administrator of the tenant's organization, and now is. */
	GRANTED,

	/** The account already was one; nothing was written. A repeated grant answers this. */
	ALREADY_ADMINISTRATOR,

	/** No such tenant schema in this namespace: the wrong namespace, or a tenant mid-move. Nothing was written. */
	TENANT_ABSENT,

	/**
	 * A state this reader's contract does not know: what a state added after 1.1.0 binds as. Never sent by web; a
	 * reader treats it as the grant not being known to have happened.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the state
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessAdministratorGrantState fromWire(String name) {
		for (HarnessAdministratorGrantState state : values()) {
			if (state.name().equals(name)) {
				return state;
			}
		}
		return UNKNOWN;
	}

	/**
	 * Whether the account is now an administrator there: {@link #GRANTED} or {@link #ALREADY_ADMINISTRATOR}.
	 *
	 * @return whether the grant holds
	 */
	public boolean holds() {
		return this == GRANTED || this == ALREADY_ADMINISTRATOR;
	}
}
