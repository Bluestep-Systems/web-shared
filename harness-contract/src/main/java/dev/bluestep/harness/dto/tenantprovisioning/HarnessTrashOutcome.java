package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/tenant-provisioning/jobs/{requestId}/trash} (1.3.0). {@code 200} with
 * {@code Cache-Control: no-store}. Idempotent: a job already trashed answers {@code TRASHED} again with nothing dropped.
 * State and content agree: {@code TRASHED} has no refusals; {@code REFUSED} dropped nothing and has refusals
 * ({@code JOB_ABSENT}, {@code JOB_RUNNING}, {@code JOB_FINALIZED}).
 *
 * @param requestId         the job's id, echoed
 * @param state             the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param droppedSchema     whether this call dropped a schema (the half-made {@code creating_U…} or {@code U…})
 * @param removedGlobalRows whether this call removed global rows the job had written for the tenant
 * @param refusals          why nothing was dropped; empty unless {@code REFUSED}
 */
public record HarnessTrashOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String requestId,
		@NotNull HarnessTrashState state,
		boolean droppedSchema,
		boolean removedGlobalRows,
		@NotNull List<@Valid @NotNull HarnessProvisioningRefusal> refusals) {

	/** Requires every component, and copies the list. */
	public HarnessTrashOutcome {
		Objects.requireNonNull(requestId, "requestId");
		Objects.requireNonNull(state, "state");
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the trash outcome must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case TRASHED -> refusals.isEmpty();
			case REFUSED -> !droppedSchema && !removedGlobalRows && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
