package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;

/**
 * One reason web refused a rollout test or apply, for a tenant or for one of its sets.
 *
 * @param code    the reason, for a client to branch on; {@link HarnessRolloutRefusalCode#UNKNOWN} only as a reader's
 *                binding of a newer one
 * @param message the reason in words, one line of plain text, never naming another tenant's data
 */
public record HarnessRolloutRefusal(@NotNull HarnessRolloutRefusalCode code, @NotNull String message) {

	/** Requires both. */
	public HarnessRolloutRefusal {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
	}
}
