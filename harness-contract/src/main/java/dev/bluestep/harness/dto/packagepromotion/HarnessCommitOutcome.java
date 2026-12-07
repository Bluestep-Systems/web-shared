package dev.bluestep.harness.dto.packagepromotion;

import dev.bluestep.harness.HarnessPaths;
import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/commit} (1.2.0). {@code 200}; {@code Cache-Control: no-store}.
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param state what the commit came to; UNKNOWN only as a reader's binding of a newer one
 * @param commit the commit sha: one element when committed or already committed, empty when refused (nothing on this wire is absent)
 * @param refusals why the step was refused or failed; empty otherwise
 */
public record HarnessCommitOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionCommitState state,
		@NotNull List<@Valid HarnessCommitSha> commit,
		@NotNull List<@Valid HarnessPromotionRefusal> refusals) {

	/** Requires every component. */
	public HarnessCommitOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		Objects.requireNonNull(commit, "commit");
		Objects.requireNonNull(refusals, "refusals");
	}
}
