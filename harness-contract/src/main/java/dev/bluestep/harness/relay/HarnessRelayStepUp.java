package dev.bluestep.harness.relay;

/**
 * What step-up a relay document needs before web-global sends it: the Console session's step-up ticket, checked by
 * web-global (never by web, and never carried on the harness wire).
 */
public enum HarnessRelayStepUp {

	/** None: every {@link HarnessRelayKind#READ} document, and only those. */
	NONE,

	/**
	 * A routine write: an open step-up window, peeked without spending a use (a form designer saves more often than a
	 * ticket has uses).
	 */
	WINDOW,

	/**
	 * A dangerous write (a delete, a permission grant, a script trigger or elevation, an endpoint, a domain, a login
	 * setting, schema apply, Features): one use of the step-up ticket per call.
	 */
	SPEND
}
