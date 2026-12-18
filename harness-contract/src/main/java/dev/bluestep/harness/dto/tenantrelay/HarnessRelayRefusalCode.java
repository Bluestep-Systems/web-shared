package dev.bluestep.harness.dto.tenantrelay;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why the tenant refused a relayed document, or part of it: web's GraphQL error codes ({@code errors[].extensions.code},
 * web's {@code docs/graphql-error-codes.md}, closed vocabulary {@code myassn.graphql.error.ErrorCode}), as the
 * document's execution answered them, and two the relay adds for itself. The gateway maps each onto Console's refusal
 * codes; how is named on each constant and is the gateway's to apply, never web's.
 */
public enum HarnessRelayRefusalCode {

	/** The id names nothing the caller can reach. Console: {@code NOT_FOUND}. */
	NOT_FOUND,

	/**
	 * The tenant refused the acting user the action; a retry fails the same way. {@link HarnessRelayRefusal#reason()}
	 * carries the tenant's reason when it gave one ({@code SYSTEM_MANAGED_FIELD}, {@code ENDORSEMENT_REQUIRED}), or
	 * {@link HarnessRelayRefusal#REASON_NOT_IN_TIERS} when web refused the call because the actor's role is not among
	 * the document's tiers. Console: {@code FORBIDDEN}, {@code not-permitted} or the tenant's reason.
	 */
	FORBIDDEN,

	/**
	 * The tenant's access gate refused the seated session for this call: the reason is the session refusal's
	 * ({@code ORGANIZATION_LOCKED}, {@code ADDRESS_NOT_ALLOWED}, {@code ADDRESS_UNREADABLE}, {@code GATE_UNAVAILABLE},
	 * or a credential reason). Console: {@code PRECONDITION tenant-locked} for a lock, {@code FORBIDDEN
	 * address-not-allowed} for an address, {@code UNAVAILABLE tenant-unavailable} when the gate could not be evaluated.
	 * The lock message, which may be HTML, is never carried.
	 */
	UNAUTHENTICATED,

	/** Other objects depend on the one a write would delete; nothing was written. Console: {@code CONFLICT dependents-exist}. */
	DEPENDENTS_EXIST,

	/**
	 * The object changed since the caller read it ({@code expectedVersion} no longer matches); nothing was written.
	 * {@link HarnessRelayRefusal#currentVersion()} carries the object's version when the tenant learned it. Console:
	 * {@code CONFLICT stale}.
	 */
	CONCURRENT_MODIFICATION,

	/** The thing already exists; nothing was written. Console: {@code CONFLICT duplicate}. */
	DUPLICATE,

	/** The write would place an object under itself; nothing was written. Console: {@code CONFLICT cycle}. */
	CYCLE,

	/** A field format conversion would lose stored values; nothing was written. Console: {@code PRECONDITION}. */
	CONVERSION_LOSES_DATA,

	/** A restore was refused as a whole; nothing was written. Console: {@code PRECONDITION}. */
	RESTORE_REFUSED,

	/** A restore cannot be made faithfully for some field; nothing was written. Console: {@code PRECONDITION}. */
	RESTORE_CONFLICT,

	/** A script snapshot was refused; nothing was written. Console: {@code PRECONDITION}. */
	PUBLISH_REFUSED,

	/**
	 * Any other refusal written for people (an in-flight build, a value its field rejects, a failed validation); may
	 * succeed later. Console: {@code PRECONDITION}, the message passed on.
	 */
	PRECONDITION,

	/** A failure, not a refusal. Console: {@code UNAVAILABLE tenant-unavailable}; its message is never passed on. */
	INTERNAL,

	/**
	 * The relay's own: the variables do not fit the document's variable definitions (a missing required variable, a
	 * value of the wrong type, a name the document does not declare). Nothing ran. Console: the gateway built the
	 * variables, so this is its own fault: {@code UNAVAILABLE}.
	 */
	INVALID_VARIABLES,

	/**
	 * The relay's own, for a {@code READ} document only: the answer's data is larger than
	 * {@link HarnessTenantRelayAnswer#MAX_DATA_BYTES}, so none is sent. A {@code WRITE} document whose answer is too
	 * large is a {@code 503} instead (the write may have happened), never this. Console: {@code UNAVAILABLE}.
	 */
	ANSWER_TOO_LARGE,

	/**
	 * A value this reader does not know: what a code a newer web adds binds as. Never sent by web. Console:
	 * {@code UNAVAILABLE tenant-unavailable}.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessRelayRefusalCode fromWire(String name) {
		for (HarnessRelayRefusalCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
