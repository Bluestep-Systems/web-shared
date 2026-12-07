package dev.bluestep.harness.dto.packagepromotion;

import dev.bluestep.harness.HarnessPaths;
import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/assign-alt-ids} (1.2.0). {@code 200}; {@code Cache-Control: no-store}.
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param assigned the altIds written by this call; empty when nothing was missing (a repeated call)
 * @param refusals why the step was refused or failed; empty otherwise
 */
public record HarnessAssignAltIdsOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull List<@Valid HarnessAssignedAltId> assigned,
		@NotNull List<@Valid HarnessPromotionRefusal> refusals) {

	/** Requires every component. */
	public HarnessAssignAltIdsOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(assigned, "assigned");
		Objects.requireNonNull(refusals, "refusals");
	}
}
