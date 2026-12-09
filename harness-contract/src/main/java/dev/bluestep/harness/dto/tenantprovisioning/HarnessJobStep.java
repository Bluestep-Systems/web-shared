package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Where a selective copy is within its phase (1.3.0), as its engine names and counts the phase's sub-steps. Some
 * steps are named but not counted ("Resolving document file references"): their index and total are both empty.
 * Whole copies and the template have no step.
 *
 * @param label the step in words, one line of plain text
 * @param index at most one element: how many of the phase's steps are done, 0 to {@code total}; empty when not counted
 * @param total at most one element: how many steps the phase has; empty when not counted, and empty exactly when
 *              {@code index} is
 */
public record HarnessJobStep(
		@NotNull @Size(max = HarnessJobPhase.MAX_LABEL) @Pattern(regexp = HarnessProvisioningRefusal.SENTENCE) String label,
		@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero Integer> index,
		@NotNull @Size(max = 1) List<@NotNull @Positive Integer> total) {

	/** Requires the label, and copies the lists. */
	public HarnessJobStep {
		Objects.requireNonNull(label, "label");
		index = List.copyOf(index);
		total = List.copyOf(total);
	}

	/**
	 * Whether the step is counted with both numbers or with neither, and the index is within the total.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a step has both its index and total, or neither, and its index is at most its total")
	public boolean isCountConsistent() {
		if (index.size() != total.size()) {
			return false;
		}
		return index.isEmpty() || index.get(0) <= total.get(0);
	}
}
