package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * What testing the moved package came to for one manifest set.
 *
 * <p>{@code PASSED} has one plan digest and one change summary and no refusals; {@code REFUSED} has refusals and
 * neither.</p>
 *
 * @param set      the manifest set
 * @param verdict  the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param digest   one element, the tested plan's digest, when {@code PASSED}; empty otherwise
 * @param changes  one element, what the plan would do, when {@code PASSED}; empty otherwise
 * @param refusals why the set was refused; empty when {@code PASSED}
 */
public record HarnessRolloutSetVerdict(
		@NotNull @Valid HarnessSetName set,
		@NotNull HarnessRolloutVerdict verdict,
		@NotNull List<@Valid @NotNull HarnessPlanDigest> digest,
		@NotNull List<@Valid @NotNull HarnessChangeSummary> changes,
		@NotNull List<@Valid @NotNull HarnessRolloutRefusal> refusals) {

	/** Requires the set and verdict, and copies the lists. */
	public HarnessRolloutSetVerdict {
		Objects.requireNonNull(set, "set");
		Objects.requireNonNull(verdict, "verdict");
		digest = List.copyOf(digest);
		changes = List.copyOf(changes);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the content agrees with the verdict ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the set's digest, changes and refusals must agree with its verdict")
	public boolean isContentConsistentWithVerdict() {
		return switch (verdict) {
			case PASSED -> digest.size() == 1 && changes.size() == 1 && refusals.isEmpty();
			case REFUSED -> digest.isEmpty() && changes.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
