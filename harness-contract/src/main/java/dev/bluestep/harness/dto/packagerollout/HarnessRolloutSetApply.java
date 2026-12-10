package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * What applying the moved package came to for one manifest set.
 *
 * <p>{@code APPLIED} has the commit the set now locks the package at and no refusals; {@code STALE} has neither (the
 * set changed after it was tested, and nothing was written); {@code REFUSED} has refusals and no commit.</p>
 *
 * @param set       the manifest set
 * @param verdict   the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param newLocked one element, the commit the package is now locked at in the set, when {@code APPLIED}; empty
 *                  otherwise
 * @param refusals  why the set was refused; empty unless {@code REFUSED}
 */
public record HarnessRolloutSetApply(
		@NotNull @Valid HarnessSetName set,
		@NotNull HarnessRolloutApplyVerdict verdict,
		@NotNull List<@Valid @NotNull HarnessCommitSha> newLocked,
		@NotNull List<@Valid @NotNull HarnessRolloutRefusal> refusals) {

	/** Requires the set and verdict, and copies the lists. */
	public HarnessRolloutSetApply {
		Objects.requireNonNull(set, "set");
		Objects.requireNonNull(verdict, "verdict");
		newLocked = List.copyOf(newLocked);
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
	@AssertTrue(message = "the set's new locked commit and refusals must agree with its verdict")
	public boolean isContentConsistentWithVerdict() {
		return switch (verdict) {
			case APPLIED -> newLocked.size() == 1 && refusals.isEmpty();
			case STALE -> newLocked.isEmpty() && refusals.isEmpty();
			case REFUSED -> newLocked.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
