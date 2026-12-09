package dev.bluestep.global.dto.tenantprovisioning;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * {@code GET /tenant-provisioning/preflight?namespace=[&source=]} (6.38.0): whether a copy of the source (no source:
 * the template) would run in the namespace, relayed from its web. Up to about 50 seconds; the worker's own checks stay
 * binding.
 *
 * @param clear  whether no check FAILs
 * @param checks every check, in the order web lists them
 * @param disk   the measurement behind {@code DISK_SPACE}; absent when it was not measured
 */
public record TenantProvisioningPreflight(boolean clear, List<TenantProvisioningCheck> checks,
		@Nullable TenantProvisioningDiskSpace disk) {

	/** Copies the list; an omitted one is empty. */
	public TenantProvisioningPreflight {
		checks = checks == null ? List.of() : List.copyOf(checks);
	}

	/** {@link #disk}, as an {@code Optional}. */
	public Optional<TenantProvisioningDiskSpace> optDisk() {
		return Optional.ofNullable(disk);
	}
}
