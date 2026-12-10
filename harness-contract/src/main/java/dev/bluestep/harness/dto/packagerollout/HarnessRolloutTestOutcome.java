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
 * web's answer to {@code POST /harness/package-rollout/{tenantId}/test} (1.5.0). {@code 200}; {@code Cache-Control:
 * no-store}; nothing is written and no key is kept, so an apply tests again. {@code PASSED} has a passing set for
 * every set that runs the package and no tenant refusals; {@code REFUSED} has tenant refusals (and then no sets) or at
 * least one refused set. Every set is tested, not only the first to fail, so the pusher is told every problem at once.
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what the test came to; UNKNOWN only as a reader's binding of a newer one
 * @param refusals why the tenant as a whole was refused (no such tenant, no account for the acting user, not
 *                 permitted, unavailable, the package not run, a named set absent); empty otherwise
 * @param sets     the verdict of each set that was tested, in the order they would be applied
 */
public record HarnessRolloutTestOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRolloutTestState state,
		@NotNull List<@Valid @NotNull HarnessRolloutRefusal> refusals,
		@NotNull List<@Valid @NotNull HarnessRolloutSetVerdict> sets) {

	/** Requires the tenant and state, and copies the lists so an answer cannot change once built. */
	public HarnessRolloutTestOutcome {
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
	@AssertTrue(message = "the rollout test's refusals and sets must agree with its state")
	public boolean isContentConsistentWithState() {
		boolean anySetRefused = sets.stream().anyMatch(set -> set.verdict() == HarnessRolloutVerdict.REFUSED);
		boolean anySetNotPassed = sets.stream().anyMatch(set -> set.verdict() != HarnessRolloutVerdict.PASSED);
		return switch (state) {
			case PASSED -> refusals.isEmpty() && !sets.isEmpty() && !anySetRefused;
			case REFUSED -> refusals.isEmpty() ? anySetNotPassed : sets.isEmpty();
			case UNKNOWN -> true;
		};
	}

	/**
	 * Whether no set has two entries. A verdict of a set a newer web added still counts as that set's one entry.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether every set appears once
	 */
	@JsonIgnore
	@AssertTrue(message = "a set has at most one entry in the test")
	public boolean isEverySetOnce() {
		return sets.stream().map(HarnessRolloutSetVerdict::set).distinct().count() == sets.size();
	}
}
