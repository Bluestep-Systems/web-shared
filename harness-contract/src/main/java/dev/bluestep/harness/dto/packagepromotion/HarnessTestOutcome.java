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
 * web's answer to {@code POST /harness/package-promotion/{tenantId}/test} (1.2.0). {@code 200};
 * {@code Cache-Control: no-store}. {@code PASSED} has no refusals; {@code FAILED} and {@code REFUSED} have them.
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what the test came to; UNKNOWN only as a reader's binding of a newer one
 * @param refusals the problems found or the reasons it could not run; empty when {@code PASSED}
 */
public record HarnessTestOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessPromotionTestState state,
		@NotNull List<@Valid @NotNull HarnessPromotionRefusal> refusals) {

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessTestOutcome {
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
	@AssertTrue(message = "the test's refusals must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case PASSED -> refusals.isEmpty();
			case FAILED, REFUSED -> !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
