package dev.bluestep.global.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * {@code GET /tenant-provisioning/sources/{tenantId}} (6.38.0): whether a tenant can be copied from, with its profile
 * and units, read from the source's own web. Pairwise checks (database and schema versions, disk) need a destination:
 * see {@link TenantProvisioningPreflight}.
 *
 * @param tenantId the source, {@code U<number>}
 * @param copyable whether it can be copied from now
 * @param reasons  why not ({@code SOURCE_NOT_FOUND}, {@code SOURCE_NAMESPACE_UNAVAILABLE}); empty when copyable
 * @param units    its units, parents before their children; empty unless copyable
 * @param profile  its profile, which a copy's form starts from; absent unless copyable
 */
public record TenantProvisioningSource(String tenantId, boolean copyable, List<TenantProvisioningReason> reasons,
		List<TenantProvisioningSourceUnit> units, @Nullable TenantProvisioningProfile profile) {

	/** Requires the id, and copies the lists; an omitted list is empty. */
	public TenantProvisioningSource {
		Objects.requireNonNull(tenantId, "tenantId");
		reasons = reasons == null ? List.of() : List.copyOf(reasons);
		units = units == null ? List.of() : List.copyOf(units);
	}

	/** {@link #profile}, as an {@code Optional}. */
	public Optional<TenantProvisioningProfile> optProfile() {
		return Optional.ofNullable(profile);
	}
}
