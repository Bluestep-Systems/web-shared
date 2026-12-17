package dev.bluestep.global.dto.registry;

import java.util.Optional;

import dev.bluestep.global.dto.domain.DomainHost;

/**
 * A host a token's owner may use, as the registry answers it (from 6.58.0):
 * {@code GET /api/v<tag>/registry/tenants/by-host/{host}/access} with the token's hash in {@code X-Access-Token},
 * {@code 200}. A token that is not live, a host no tenant serves, and a tenant the owner may not use are one plain
 * {@code 404}, so the answer says nothing about which it was.
 *
 * <p>"May use" is the tenant catalog's rule ({@code OrgRegistryService} in web-global, the same rule the gateway's
 * tenant listing applies, without its AI-tools filter): a fleet-scope account any tenant, locked out or not; a
 * reseller-scope account the open tenants of its reseller; any other account the open tenants it is vouched into.
 * The gateway asks it for b6p's git credential helper (CU-1k5g91bw26f), which hands the token to a BlueStep site's
 * git only after this says yes.</p>
 *
 * @param tenantId the tenant serving the host, {@code U<seqnum>}
 * @param host     the host asked about, as the registry holds it (lower-case)
 * @param via      how the owner reaches it: {@value #FLEET}, {@value #RESELLER} or {@value #VOUCHED}. A string, as
 *                 {@link dev.bluestep.global.dto.accesstoken.TokenCheckResponse}'s scopes are, so a reader older than
 *                 the app reads a way it does not know rather than failing to bind the answer; {@link #knownVia()}
 *                 reads it
 */
public record RegistryHostAccessResponse(String tenantId, DomainHost host, String via) {

	/** A fleet-scope account: any tenant. */
	public static final String FLEET = "fleet";
	/** A reseller-scope account: a tenant of its reseller. */
	public static final String RESELLER = "reseller";
	/** Any other account: a tenant it is vouched into. */
	public static final String VOUCHED = "vouched";

	/**
	 * {@link #via} when this release knows it, empty otherwise. Not a wire property.
	 *
	 * @return the way, one of the three constants
	 */
	public Optional<String> knownVia() {
		// Jackson binds an omitted member to null whatever the null-marking says.
		if (via == null) {
			return Optional.empty();
		}
		return switch (via) {
			case FLEET, RESELLER, VOUCHED -> Optional.of(via);
			default -> Optional.empty();
		};
	}
}
