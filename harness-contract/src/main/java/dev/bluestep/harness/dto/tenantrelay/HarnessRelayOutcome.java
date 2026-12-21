package dev.bluestep.harness.dto.tenantrelay;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * What came of a relay call. Only {@link #ANSWERED} carries data; the gateway answers {@link #NOT_SEATED},
 * {@link #TENANT_ABSENT} and a refusal of reach alike, as Console's {@code NOT_FOUND} with no reason, so a tenant out
 * of reach cannot be told from one that does not exist.
 */
public enum HarnessRelayOutcome {

	/**
	 * The document ran. Its data is in the answer, with a refusal for each field that failed (a read may answer in
	 * part); a {@code WRITE} document the tenant refuses answers {@link #REFUSED} instead.
	 */
	ANSWERED,

	/**
	 * The tenant refused the document as a whole: at least one refusal and no data. Nothing was written (an outcome
	 * that may have written is a {@code 503}, never this).
	 */
	REFUSED,

	/**
	 * The tenant's sign-in funnel would not seat the acting user (not staff there and not a member, a demoted super, a
	 * disabled account). Nothing ran.
	 */
	NOT_SEATED,

	/**
	 * This web carries no document of the id with that hash, or carries it but the call's negotiated tag is older than
	 * the document's {@code since}. Nothing ran. Console: {@code UNAVAILABLE not-available}. The 1.11.0 registry call
	 * only; a 1.12.0 tenant GraphQL call never answers it.
	 */
	DOCUMENT_UNKNOWN,

	/** The path's tenant is not in this namespace. Nothing ran. */
	TENANT_ABSENT,

	/**
	 * 1.12.0, a tenant GraphQL call only: the document parses, but does not validate against this web's schema (it
	 * names a field or type this web does not have, typically because the tenant runs an older web). Nothing ran.
	 * Console: {@code UNAVAILABLE not-available}, never a failure. A document that does not parse, selects no single
	 * operation, or is not of the type web-global said is a {@code 400} instead, never this.
	 */
	DOCUMENT_INVALID,

	/**
	 * A value this reader does not know: what an outcome a newer web adds binds as. Never sent by web; the gateway
	 * treats it as an unknown effect.
	 */
	UNKNOWN;

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessRelayOutcome fromWire(String name) {
		for (HarnessRelayOutcome value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
