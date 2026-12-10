package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * Which saves a unit records (web's {@code SaveFlowConfig.Scope}, {@code saveFlow.scope}). A scope inherits as a
 * whole: the nearest unit that sets one supplies all of it.
 *
 * <p>Bounds and repeats are checked only as the body of a set request ({@link HarnessSaveFlowConfig.Write}); a read
 * answer is held to its shape.</p>
 *
 * @param allOutcomes whether the scope names no outcomes, which keeps every save (the stored {@code outcomes} is
 *                    absent); true leaves {@code outcomes} empty
 * @param outcomes    the outcomes whose saves are kept, when the scope names them; an empty list with
 *                    {@code allOutcomes} false keeps none
 * @param slowMs      at most one element, the duration in milliseconds past which a landed save counts as slow; empty
 *                    for web's default (1000)
 * @param allForms    whether the scope names no forms, which records every form's saves (the stored {@code forms} is
 *                    absent); true leaves {@code forms} empty
 * @param forms       the ids of the forms whose saves are recorded, when the scope names them; web's key text
 */
public record HarnessSaveFlowScope(
		boolean allOutcomes,
		@NotNull List<@NotNull HarnessSaveFlowScopeOutcome> outcomes,
		@NotNull @Size(max = 1) List<@NotNull @Positive(groups = HarnessSaveFlowConfig.Write.class) Integer> slowMs,
		boolean allForms,
		@NotNull List<@NotBlank(groups = HarnessSaveFlowConfig.Write.class) String> forms) {

	/** Requires every component, and copies the lists so a scope cannot change once built. */
	public HarnessSaveFlowScope {
		outcomes = List.copyOf(Objects.requireNonNull(outcomes, "outcomes"));
		slowMs = List.copyOf(Objects.requireNonNull(slowMs, "slowMs"));
		forms = List.copyOf(Objects.requireNonNull(forms, "forms"));
	}

	/**
	 * No outcomes listed with {@code allOutcomes}, no forms listed with {@code allForms}.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the lists agree with their flags
	 */
	@JsonIgnore
	@AssertTrue(message = "allOutcomes lists no outcomes and allForms lists no forms")
	public boolean isListsConsistentWithFlags() {
		return (!allOutcomes || outcomes.isEmpty()) && (!allForms || forms.isEmpty());
	}

	/**
	 * No outcome and no form named twice, and no unrecognised outcome, as web refuses on a write
	 * ({@link HarnessSaveFlowConfig.Write} group only).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the lists hold each known value at most once
	 */
	@JsonIgnore
	@AssertTrue(groups = HarnessSaveFlowConfig.Write.class,
		message = "outcomes or forms name a value more than once, or an outcome this contract does not know")
	public boolean isOutcomesAndFormsKnownAndDistinct() {
		return outcomes.stream().distinct().count() == outcomes.size()
			&& !outcomes.contains(HarnessSaveFlowScopeOutcome.UNKNOWN)
			&& forms.stream().distinct().count() == forms.size();
	}
}
