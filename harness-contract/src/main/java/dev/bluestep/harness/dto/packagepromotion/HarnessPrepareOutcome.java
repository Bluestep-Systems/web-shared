package dev.bluestep.harness.dto.packagepromotion;

import dev.bluestep.harness.HarnessPaths;
import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/prepare} (1.2.0). {@code 200} for a valid id and body; {@code Cache-Control: no-store}. Nothing is written.
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param state the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param objectsMissingAltIds objects of the promotion closure, fields excepted, with no altId (R-82); empty when none
 * @param proposedPackageYaml the proposed package.yaml: the script as provides, its closure as requires, version 0.1.0, an origin: block (R-84); empty when refused
 * @param masterHead one element: the origin repo master head the proposal was made against, to hand back as expectedMasterHead; empty when refused
 * @param refusals why the step was refused or failed; empty otherwise
 */
public record HarnessPrepareOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionPrepareState state,
		@NotNull List<@Valid HarnessObjectRef> objectsMissingAltIds,
		@NotNull String proposedPackageYaml,
		@NotNull List<@Valid HarnessCommitSha> masterHead,
		@NotNull List<@Valid HarnessPromotionRefusal> refusals) {

	/** Requires every component. */
	public HarnessPrepareOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		Objects.requireNonNull(objectsMissingAltIds, "objectsMissingAltIds");
		Objects.requireNonNull(proposedPackageYaml, "proposedPackageYaml");
		Objects.requireNonNull(masterHead, "masterHead");
		Objects.requireNonNull(refusals, "refusals");
	}
}
