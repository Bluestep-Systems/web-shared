package dev.bluestep.harness.dto.packagepromotion;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/assign-alt-ids} (1.2.0). {@code 200};
 * {@code Cache-Control: no-store}. Atomic: every missing altId is written in one tenant transaction, or none is. So
 * {@code ASSIGNED} lists what was written, {@code NOTHING_MISSING} writes and lists nothing, and {@code REFUSED}
 * wrote nothing, with refusals.
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what came of it; UNKNOWN only as a reader's binding of a newer one
 * @param assigned the altIds written by this call; empty unless {@code ASSIGNED}
 * @param refusals why nothing was written; empty unless {@code REFUSED}
 */
public record HarnessAssignAltIdsOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessAssignAltIdsState state,
		@NotNull List<@Valid @NotNull HarnessAssignedAltId> assigned,
		@NotNull List<@Valid @NotNull HarnessPromotionRefusal> refusals) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessAssignAltIdsOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		assigned = List.copyOf(assigned);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the lists agree with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "the assignment's lists must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case ASSIGNED -> !assigned.isEmpty() && refusals.isEmpty();
			case NOTHING_MISSING -> assigned.isEmpty() && refusals.isEmpty();
			case REFUSED -> assigned.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
