package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST /harness/save-flow/{tenantId}/set-settings} (1.4.0). {@code 200} for a valid tenant id
 * and a body that binds, whatever came of the write; {@code 400} for an id that is not {@code U<number>}, or a body
 * that does not bind; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: {@code SAVED} carries the unit's settings after the write and {@code STALE_VERSION} its
 * current ones (with the version to retry against); {@code REFUSED} carries the refusals and nothing else; the absent
 * states carry nothing.</p>
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what came of the write; UNKNOWN only as a reader's binding of a newer one
 * @param unit     one element, the unit's settings, with {@code SAVED} or {@code STALE_VERSION}; empty otherwise
 * @param refusals why web refused the value, in words for the super user, naming no ids; empty unless
 *                 {@code REFUSED}
 */
public record HarnessSetSaveFlowOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessSetSaveFlowState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessUnitSaveFlow> unit,
		@NotNull List<@NotBlank String> refusals) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessSetSaveFlowOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		unit = List.copyOf(Objects.requireNonNull(unit, "unit"));
		refusals = List.copyOf(Objects.requireNonNull(refusals, "refusals"));
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the outcome's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case SAVED, STALE_VERSION -> unit.size() == 1 && refusals.isEmpty();
			case REFUSED -> unit.isEmpty() && !refusals.isEmpty();
			case TENANT_ABSENT, NOT_FOUND -> unit.isEmpty() && refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
