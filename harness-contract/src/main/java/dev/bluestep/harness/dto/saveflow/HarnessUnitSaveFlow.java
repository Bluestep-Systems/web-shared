package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * One unit's save flow settings: its own {@code saveFlow}, the effective one it inherits, and the unit's version, to
 * hand back as {@link HarnessSetSaveFlowRequest#expectedVersion()} when writing.
 *
 * @param unitId    the unit's id, web's key text (the root unit's when the read named none)
 * @param version   the unit's row version now
 * @param own       at most one element, the unit's own {@code saveFlow}; empty when its config holds none (every part
 *                  inherited)
 * @param effective what applies to the unit's saves, and where each part came from
 */
public record HarnessUnitSaveFlow(
		@NotBlank String unitId,
		@PositiveOrZero int version,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessSaveFlowConfig> own,
		@NotNull @Valid HarnessEffectiveSaveFlow effective) {

	/** Requires every component, and copies the list. */
	public HarnessUnitSaveFlow {
		Objects.requireNonNull(unitId, "unitId");
		own = List.copyOf(Objects.requireNonNull(own, "own"));
		Objects.requireNonNull(effective, "effective");
	}
}
