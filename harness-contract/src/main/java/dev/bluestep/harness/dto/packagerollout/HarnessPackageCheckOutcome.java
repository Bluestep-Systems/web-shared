package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * web's answer to {@code POST /harness/package-check} (1.4.0). {@code 200}; {@code Cache-Control: no-store}.
 * {@code PASSED} has no findings; {@code FAILED} has them. A malformed push is thereby refused before any consumer is
 * tested.
 *
 * @param state    what the check came to; UNKNOWN only as a reader's binding of a newer one
 * @param findings every problem found, not only the first; empty when {@code PASSED}
 */
public record HarnessPackageCheckOutcome(
		@NotNull HarnessPackageCheckState state,
		@NotNull List<@Valid @NotNull HarnessPackageFinding> findings) {

	/** Requires the state, and copies the list so an answer cannot change once built. */
	public HarnessPackageCheckOutcome {
		Objects.requireNonNull(state, "state");
		findings = List.copyOf(findings);
	}

	/**
	 * Whether the findings agree with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "the check's findings must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case PASSED -> findings.isEmpty();
			case FAILED -> !findings.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
