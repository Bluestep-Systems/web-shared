package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/tenant-provisioning/jobs/{requestId}/trash} (1.3.0), sent to the destination's
 * namespace: drop a failed or long-stale job's half-made schema and any global rows it wrote, and mark it
 * {@code TRASHED}. The job is the path's, never the body's. web refuses a job that is running with a heartbeat younger
 * than 15 minutes ({@code JOB_RUNNING}) or whose tenant is live ({@code JOB_FINALIZED}).
 *
 * @param actingUser the fleet super who asked, for web's audit
 */
public record HarnessTrashRequest(@NotNull @Valid HarnessActingUser actingUser) {

	/** Requires the acting user. */
	public HarnessTrashRequest {
		Objects.requireNonNull(actingUser, "actingUser");
	}
}
