package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.OptionalInt;

import org.jspecify.annotations.Nullable;

/**
 * Where a selective copy is within its phase (6.38.0). Whole copies and the template have no step.
 *
 * @param label the step in words
 * @param index how many of the phase's steps are done; absent when not counted
 * @param total how many steps the phase has; absent when not counted
 */
public record TenantProvisioningStep(String label, @Nullable Integer index, @Nullable Integer total) {

	/** Requires the label. */
	public TenantProvisioningStep {
		Objects.requireNonNull(label, "label");
	}

	/** {@link #index}, as an {@code OptionalInt}. */
	public OptionalInt optIndex() {
		return index == null ? OptionalInt.empty() : OptionalInt.of(index);
	}

	/** {@link #total}, as an {@code OptionalInt}. */
	public OptionalInt optTotal() {
		return total == null ? OptionalInt.empty() : OptionalInt.of(total);
	}
}
