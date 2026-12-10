package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/package-rollout/{tenantId}/apply} (1.5.0). {@code 200}; {@code Cache-Control:
 * no-store}. Each set is tested and then applied back to back, as the acting user, in the order of their latest
 * applies; a set that was applied by someone else meanwhile is {@code STALE}, and the caller tries again. Applying is
 * idempotent: a set already locked at the commit is {@code APPLIED} again with nothing written.
 * {@code APPLIED} has every set applied and no tenant refusals; {@code INCOMPLETE} has some set applied and some not;
 * {@code REFUSED} has none applied.
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what the apply came to; UNKNOWN only as a reader's binding of a newer one
 * @param refusals why the tenant as a whole was refused, as for the test; empty otherwise
 * @param sets     the outcome of each set tried, in the order they were applied; empty when the tenant was refused
 */
public record HarnessRolloutApplyOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRolloutApplyState state,
		@NotNull List<@Valid @NotNull HarnessRolloutRefusal> refusals,
		@NotNull List<@Valid @NotNull HarnessRolloutSetApply> sets) {

	/** Requires the tenant and state, and copies the lists so an answer cannot change once built. */
	public HarnessRolloutApplyOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		refusals = List.copyOf(refusals);
		sets = List.copyOf(sets);
	}

	/**
	 * Whether the refusals and sets agree with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "the rollout apply's refusals and sets must agree with its state")
	public boolean isContentConsistentWithState() {
		long applied = sets.stream().filter(set -> set.verdict() == HarnessRolloutApplyVerdict.APPLIED).count();
		return switch (state) {
			case APPLIED -> refusals.isEmpty() && !sets.isEmpty() && sets.stream().noneMatch(set -> set.verdict() == HarnessRolloutApplyVerdict.STALE
				|| set.verdict() == HarnessRolloutApplyVerdict.REFUSED);
			case INCOMPLETE -> refusals.isEmpty() && applied > 0 && applied < sets.size();
			case REFUSED -> applied == 0 && (refusals.isEmpty() ? !sets.isEmpty() : sets.isEmpty());
			case UNKNOWN -> true;
		};
	}

	/**
	 * Whether no set has two entries.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether every set appears once
	 */
	@JsonIgnore
	@AssertTrue(message = "a set has at most one entry in the apply")
	public boolean isEverySetOnce() {
		return sets.stream().map(HarnessRolloutSetApply::set).distinct().count() == sets.size();
	}
}
