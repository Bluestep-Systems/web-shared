package dev.bluestep.global.dto.tenantrequest;

import java.util.List;

/**
 * {@code GET /tenant-requests/mine} and {@code GET /tenant-requests[?status=]} (6.64.0): tenant requests, newest first.
 *
 * @param requests the requests; at most the newest 200 of the full list
 */
public record TenantRequestList(List<TenantRequestView> requests) {

	/** Copies the list; an omitted one is empty. */
	public TenantRequestList {
		requests = requests == null ? List.of() : List.copyOf(requests);
	}
}
