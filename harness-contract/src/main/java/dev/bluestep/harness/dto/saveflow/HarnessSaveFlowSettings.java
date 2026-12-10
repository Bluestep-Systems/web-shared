package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code GET /harness/save-flow/{tenantId}/settings[?unit=<unitId>]} (1.4.0): a unit's own and
 * effective {@code saveFlow} settings; the root unit's when no {@code unit} is named. {@code 200} for a valid tenant id,
 * including for an absent tenant or unit; {@code Cache-Control: no-store}.
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param state  what web found; UNKNOWN only as a reader's binding of a newer one
 * @param unit   one element, the unit's settings, when {@code FOUND}; empty otherwise
 */
public record HarnessSaveFlowSettings(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessSaveFlowReadState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessUnitSaveFlow> unit) {

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessSaveFlowSettings {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		unit = List.copyOf(Objects.requireNonNull(unit, "unit"));
	}

	/**
	 * The unit was found.
	 *
	 * @param tenant the tenant
	 * @param unit   its settings
	 * @return the answer
	 */
	public static HarnessSaveFlowSettings found(String tenant, HarnessUnitSaveFlow unit) {
		return new HarnessSaveFlowSettings(tenant, HarnessSaveFlowReadState.FOUND, List.of(unit));
	}

	/**
	 * Nothing to show: the tenant or the unit is not here.
	 *
	 * @param tenant the tenant
	 * @param state  {@code TENANT_ABSENT} or {@code NOT_FOUND}
	 * @return the answer
	 */
	public static HarnessSaveFlowSettings missing(String tenant, HarnessSaveFlowReadState state) {
		return new HarnessSaveFlowSettings(tenant, state, List.of());
	}

	/**
	 * Settings only with {@code FOUND} ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the settings agree with the state
	 */
	@JsonIgnore
	@AssertTrue(message = "settings only when FOUND")
	public boolean isUnitConsistentWithState() {
		return switch (state) {
			case FOUND -> unit.size() == 1;
			case TENANT_ABSENT, NOT_FOUND -> unit.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
