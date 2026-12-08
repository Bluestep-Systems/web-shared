package dev.bluestep.global.dto.tenantprovisioning;

import java.util.List;

/**
 * {@code GET /tenant-provisioning/requests[?includeClosed=true]} (6.38.0): open requests first, newest first; with
 * {@code includeClosed}, also those that reached {@code DONE}, {@code REFUSED} or {@code TRASHED} in the last 30 days.
 *
 * @param jobs the requests
 */
public record TenantProvisioningJobs(List<TenantProvisioningJob> jobs) {

	/** Copies the list; an omitted one is empty. */
	public TenantProvisioningJobs {
		jobs = jobs == null ? List.of() : List.copyOf(jobs);
	}
}
