package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST /harness/tenant-provisioning/jobs} (1.3.0). {@code 200} with {@code Cache-Control:
 * no-store} for a body that binds; {@code 400} for one that does not. State and content agree: {@code ACCEPTED} and
 * {@code ALREADY_ACCEPTED} carry the job (whose id is the request's) and no refusals; {@code REFUSED} carries no job and
 * at least one refusal, and nothing was written.
 *
 * @param requestId the request's id, echoed
 * @param state     the verdict; UNKNOWN only as a reader's binding of a newer one (web-global then asks the job's
 *                  status before it sends again)
 * @param job       at most one element: the job as it stands; empty unless accepted
 * @param refusals  why nothing was queued; empty unless {@code REFUSED}
 */
public record HarnessProvisioningAccepted(
		@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String requestId,
		@NotNull HarnessSubmitState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessProvisioningJob> job,
		@NotNull List<@Valid @NotNull HarnessProvisioningRefusal> refusals) {

	/** Requires every component, and copies the lists. */
	public HarnessProvisioningAccepted {
		Objects.requireNonNull(requestId, "requestId");
		Objects.requireNonNull(state, "state");
		job = List.copyOf(job);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the submit's answer must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case ACCEPTED, ALREADY_ACCEPTED -> job.size() == 1 && job.get(0).requestId().equals(requestId)
				&& refusals.isEmpty();
			case REFUSED -> job.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
