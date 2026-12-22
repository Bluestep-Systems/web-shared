package dev.bluestep.harness.relay;

/**
 * The relay registry is not one this artifact can serve: a manifest that does not parse, a classification that is not
 * complete, a document whose text does not hash to the hash the manifest pins. The registry fails closed: nothing of it
 * is served.
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
public final class HarnessRelayRegistryException extends IllegalStateException {

	private static final long serialVersionUID = 1L;

	/**
	 * @param message what is wrong, naming the document or the manifest key
	 */
	public HarnessRelayRegistryException(String message) {
		super(message);
	}
}
