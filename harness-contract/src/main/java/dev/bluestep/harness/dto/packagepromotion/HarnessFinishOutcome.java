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
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/finish} (1.2.0). {@code 200};
 * {@code Cache-Control: no-store}. {@code FINISHED} and {@code ALREADY_FINISHED} have no refusals; {@code REFUSED}
 * has them.
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what finishing came to; UNKNOWN only as a reader's binding of a newer one
 * @param refusals why nothing changed; empty unless {@code REFUSED}
 */
public record HarnessFinishOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionFinishState state,
		@NotNull List<@Valid @NotNull HarnessPromotionRefusal> refusals) {

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessFinishOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the refusals agree with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "the finish outcome's refusals must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FINISHED, ALREADY_FINISHED -> refusals.isEmpty();
			case REFUSED -> !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
