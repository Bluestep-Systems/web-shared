package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code GET /harness/tenant-provisioning/jobs?id=<requestId>&id=…} (1.3.0), asked of the destination's
 * namespace with 1 to {@value HarnessPaths#MAX_JOB_IDS} ids: every id asked, once, either as a job or as absent. Only
 * jobs whose namespace is this one are answered; any other id is absent. {@code 200} with
 * {@code Cache-Control: no-store}; {@code 400} for no id, too many, or one that is not a request id.
 *
 * @param jobs   the jobs found, in the order asked
 * @param absent the ids asked that name no job here, in the order asked; web-global reads an id it submitted and was
 *               accepted as the job lost
 */
public record HarnessProvisioningJobs(
		@NotNull @Size(max = HarnessPaths.MAX_JOB_IDS) List<@Valid @NotNull HarnessProvisioningJob> jobs,
		@NotNull @Size(max = HarnessPaths.MAX_JOB_IDS) List<@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String> absent) {

	/** Requires both, and copies them. */
	public HarnessProvisioningJobs {
		jobs = List.copyOf(jobs);
		absent = List.copyOf(absent);
	}

	/**
	 * Whether no id is answered twice.
	 *
	 * @return whether none is
	 */
	@JsonIgnore
	@AssertTrue(message = "every id is answered once")
	public boolean isEveryIdAnsweredOnce() {
		List<String> ids = Stream.concat(jobs.stream().map(HarnessProvisioningJob::requestId), absent.stream()).toList();
		return ids.stream().distinct().count() == ids.size() && ids.size() <= HarnessPaths.MAX_JOB_IDS;
	}
}
