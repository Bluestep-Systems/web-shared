package dev.bluestep.harness.relay;

/**
 * What step-up a relay document needs before web-global sends it: the Console session's step-up ticket, checked by
 * web-global (never by web, and never carried on the harness wire).
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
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
