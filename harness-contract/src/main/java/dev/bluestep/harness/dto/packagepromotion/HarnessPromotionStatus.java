package dev.bluestep.harness.dto.packagepromotion;

import dev.bluestep.harness.HarnessPaths;
import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code GET /harness/package-promotion/{tenantId}/status?classid=&seqnum=} (1.2.0): where one script's promotion stands, worked out from what is stored (R-81). {@code 200}; {@code Cache-Control: no-store}. Needs no acting user: it reads.
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param stage the stage; UNKNOWN only as a reader's binding of a newer one
 * @param commit the committed sha once there is one; empty before
 * @param repoName the marketplace repository once adopted; empty before
 * @param frozen whether the script carries the frozen property
 */
public record HarnessPromotionStatus(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionStage stage,
		@NotNull List<@Valid HarnessCommitSha> commit,
		@NotNull List<@Valid HarnessRepoName> repoName,
		boolean frozen) {

	/** Requires every component. */
	public HarnessPromotionStatus {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(stage, "stage");
		Objects.requireNonNull(commit, "commit");
		Objects.requireNonNull(repoName, "repoName");
	}
}
