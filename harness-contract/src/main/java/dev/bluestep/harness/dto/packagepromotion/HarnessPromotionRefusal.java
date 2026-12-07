package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;

/**
 * One reason web refused or failed a promotion step.
 *
 * @param code    the reason, for a client to branch on; {@link HarnessPromotionRefusalCode#UNKNOWN} only as a
 *                reader's binding of a newer one
 * @param message the reason in words for the promoter, never naming another tenant's data
 */
public record HarnessPromotionRefusal(@NotNull HarnessPromotionRefusalCode code, @NotNull String message) {

	/** Requires both. */
	public HarnessPromotionRefusal {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
	}
}
