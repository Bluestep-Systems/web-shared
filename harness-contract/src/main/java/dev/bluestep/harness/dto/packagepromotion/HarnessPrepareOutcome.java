package dev.bluestep.harness.dto.packagepromotion;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/prepare} (1.2.0). {@code 200} for a valid id and
 * body; {@code Cache-Control: no-store}. Nothing is written. State and content agree (checked by Bean Validation, as
 * on the other harness shapes): {@code READY} has a package.yaml, at most one proposed name, one master head, no missing
 * altIds and no refusals; {@code ALT_IDS_MISSING} lists the objects and proposes nothing; {@code REFUSED} proposes
 * nothing and has refusals.
 *
 * @param tenant               the tenant asked about, {@code U<number>}
 * @param state                the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param objectsMissingAltIds objects of the promotion closure, fields excepted, with no altId (R-82), the script
 *                             included; empty unless {@code ALT_IDS_MISSING}
 * @param proposedPackageYaml  the proposed package.yaml: the script as provides, its closure as requires, version
 *                             0.1.0, an origin: block (R-84); empty unless {@code READY}
 * @param proposedName         at most one element, {@link HarnessRepoName#proposedFor(HarnessAltId)} of the script's altId (empty when it has no name to propose: the promoter types one),
 *                             which the promoter may edit; empty unless {@code READY}
 * @param masterHead           one element: the origin repo master head the proposal was made against, to hand back
 *                             as expectedMasterHead; empty unless {@code READY}
 * @param refusals             why prepare refused; empty unless {@code REFUSED}
 */
public record HarnessPrepareOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionPrepareState state,
		@NotNull List<@Valid @NotNull HarnessObjectRef> objectsMissingAltIds,
		@NotNull String proposedPackageYaml,
		@NotNull List<@Valid @NotNull HarnessRepoName> proposedName,
		@NotNull List<@Valid @NotNull HarnessCommitSha> masterHead,
		@NotNull List<@Valid @NotNull HarnessPromotionRefusal> refusals) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessPrepareOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		Objects.requireNonNull(proposedPackageYaml, "proposedPackageYaml");
		objectsMissingAltIds = List.copyOf(objectsMissingAltIds);
		proposedName = List.copyOf(proposedName);
		masterHead = List.copyOf(masterHead);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the prepare outcome's content must agree with its state")
	public boolean isContentConsistentWithState() {
		boolean noProposal = proposedPackageYaml.isBlank() && proposedName.isEmpty() && masterHead.isEmpty();
		return switch (state) {
			case READY -> !proposedPackageYaml.isBlank() && proposedName.size() <= 1 && masterHead.size() == 1
				&& objectsMissingAltIds.isEmpty() && refusals.isEmpty();
			case ALT_IDS_MISSING -> noProposal && !objectsMissingAltIds.isEmpty() && refusals.isEmpty();
			case REFUSED -> noProposal && objectsMissingAltIds.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
