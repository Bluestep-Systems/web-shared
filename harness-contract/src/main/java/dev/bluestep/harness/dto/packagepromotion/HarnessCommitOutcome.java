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
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/commit} (1.2.0). {@code 200};
 * {@code Cache-Control: no-store}. {@code COMMITTED} and {@code ALREADY_COMMITTED} carry exactly one commit and no
 * refusals; {@code REFUSED} carries no commit and refusals.
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what the commit came to; UNKNOWN only as a reader's binding of a newer one
 * @param commit   one element, the commit sha, when committed or already committed; empty when refused
 * @param refusals why nothing was committed; empty unless {@code REFUSED}
 */
public record HarnessCommitOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionCommitState state,
		@NotNull List<@Valid @NotNull HarnessCommitSha> commit,
		@NotNull List<@Valid @NotNull HarnessPromotionRefusal> refusals) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessCommitOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		commit = List.copyOf(commit);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the commit and refusals agree with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "the commit outcome's commit and refusals must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case COMMITTED, ALREADY_COMMITTED -> commit.size() == 1 && refusals.isEmpty();
			case REFUSED -> commit.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
