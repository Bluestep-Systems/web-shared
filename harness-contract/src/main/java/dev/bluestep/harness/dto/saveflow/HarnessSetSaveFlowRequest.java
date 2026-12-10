package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.ConvertGroup;
import jakarta.validation.groups.Default;

/**
 * The body of {@code POST /harness/save-flow/{tenantId}/set-settings} (1.4.0): replace one unit's own
 * {@code saveFlow} with the one sent, whole, or clear it. The tenant is the path's, never the body's.
 *
 * <p>A stale write is refused: web writes only while the unit's version is still {@code expectedVersion}
 * ({@link HarnessSetSaveFlowState#STALE_VERSION} otherwise). The value goes through web's strict config write, the same
 * as its own GraphQL {@code saveFlow} setter, and every other key of the unit's config is left as it is.</p>
 *
 * <p>Validating a request with the default group holds {@code saveFlow} to web's write rules
 * ({@link HarnessSaveFlowConfig.Write}), which a read answer's setting is not.</p>
 *
 * @param actingUser      the global user the write runs as, by web-global's key for them (the BlueStep super user
 *                        signed in to Console), so the unit's change history names the real person
 * @param unitId          the unit, web's key text (as {@link HarnessUnitSaveFlow#unitId()} gave it)
 * @param expectedVersion the unit's version the caller last read ({@link HarnessUnitSaveFlow#version()})
 * @param saveFlow        at most one element, the unit's new {@code saveFlow}; empty to clear it, so every part is
 *                        inherited again
 */
public record HarnessSetSaveFlowRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotBlank String unitId,
		@PositiveOrZero int expectedVersion,
		@NotNull @Size(max = 1) List<@Valid @ConvertGroup(from = Default.class, to = HarnessSaveFlowConfig.Write.class)
			@NotNull HarnessSaveFlowConfig> saveFlow) {

	/** Requires every component, and copies the list so a request cannot change once built. */
	public HarnessSetSaveFlowRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(unitId, "unitId");
		saveFlow = List.copyOf(Objects.requireNonNull(saveFlow, "saveFlow"));
	}
}
