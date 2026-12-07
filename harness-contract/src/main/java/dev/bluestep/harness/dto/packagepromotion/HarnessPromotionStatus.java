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
 * web's answer to {@code GET /harness/package-promotion/{tenantId}/status?classid=&seqnum=} (1.2.0): where one
 * script's promotion stands, worked out from what is stored (R-81). {@code 200} for a valid id, including for an
 * absent tenant or script (stages {@code TENANT_ABSENT}, {@code SCRIPT_ABSENT}: a 404 means an unavailable route);
 * {@code Cache-Control: no-store}. Needs no acting user: it reads.
 *
 * <p>Stage and content agree: the absent stages and {@code NOT_STARTED} are unfrozen with no commit or repository;
 * {@code FROZEN} is frozen with none; {@code COMMITTED} has the commit; {@code ADOPTED} and {@code FINISHED} have the
 * commit and the repository.</p>
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param stage    the stage; UNKNOWN only as a reader's binding of a newer one
 * @param commit   one element, the committed sha, from {@code COMMITTED} on; empty before
 * @param repoName one element, the marketplace repository, from {@code ADOPTED} on; empty before
 * @param frozen   whether the script carries the frozen property
 */
public record HarnessPromotionStatus(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionStage stage,
		@NotNull List<@Valid @NotNull HarnessCommitSha> commit,
		@NotNull List<@Valid @NotNull HarnessRepoName> repoName,
		boolean frozen) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessPromotionStatus {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(stage, "stage");
		commit = List.copyOf(commit);
		repoName = List.copyOf(repoName);
	}

	/**
	 * Whether the content agrees with the stage ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the status's content must agree with its stage")
	public boolean isContentConsistentWithStage() {
		return switch (stage) {
			case TENANT_ABSENT, SCRIPT_ABSENT, NOT_STARTED -> !frozen && commit.isEmpty() && repoName.isEmpty();
			case FROZEN -> frozen && commit.isEmpty() && repoName.isEmpty();
			case COMMITTED -> commit.size() == 1 && repoName.isEmpty();
			case ADOPTED, FINISHED -> commit.size() == 1 && repoName.size() == 1;
			case UNKNOWN -> true;
		};
	}
}
