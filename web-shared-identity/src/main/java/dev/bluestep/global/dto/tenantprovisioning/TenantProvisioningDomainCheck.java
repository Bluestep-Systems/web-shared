package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * {@code GET /tenant-provisioning/domain-checks?prefix=&reseller=&namespace=} (6.38.0): whether a new tenant's host
 * would be free, answered by web-global alone (it owns reserved prefixes, hosts in use and resellers' domains). The
 * prefix is lowercased; the suffix is the reseller's domain, else the namespace's default. Fails closed.
 *
 * @param host      the host as it would be made, {@code prefix.suffix}
 * @param available whether it is free
 * @param reason    why not ({@code DOMAIN_INVALID}, {@code DOMAIN_RESERVED}, {@code DOMAIN_TAKEN},
 *                  {@code RESELLER_NOT_FOUND}, {@code NAMESPACE_UNAVAILABLE}); absent when available
 */
public record TenantProvisioningDomainCheck(String host, boolean available, @Nullable TenantProvisioningReason reason) {

	/** Requires the host. */
	public TenantProvisioningDomainCheck {
		Objects.requireNonNull(host, "host");
	}

	/** {@link #reason}, as an {@code Optional}. */
	public Optional<TenantProvisioningReason> optReason() {
		return Optional.ofNullable(reason);
	}
}
