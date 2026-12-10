package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * A unit's effective save flow settings (web's {@code EffectiveSaveFlowView}, {@code Unit.effectiveSaveFlow}): each
 * part's resolved value, and the id of the unit it came from. A {@code ...From} list is empty where no unit up the
 * tree sets the part, and the default applies. Lists are sorted, as web sorts them.
 *
 * <p>A read answer, held to its shape only: web tolerates a stored limit or retention outside its write bounds, so none
 * is range-checked here.</p>
 *
 * @param track                what is recorded; empty when nothing is
 * @param trackFrom            at most one element, the unit that sets {@code track}
 * @param allOutcomes          whether every save is kept (no unit's scope names outcomes); true leaves
 *                             {@code outcomes} empty
 * @param outcomes             the outcomes whose saves are kept, when a scope names them
 * @param slowMs               the duration past which a landed save counts as slow
 * @param allForms             whether every form's saves are recorded; true leaves {@code forms} empty
 * @param forms                the ids of the forms whose saves are recorded, when a scope names them
 * @param scopeFrom            at most one element, the unit that sets the scope ({@code outcomes}, {@code slowMs},
 *                             {@code forms})
 * @param maxNewEntries        at most one element, the most entries formulas may create in one save; empty for no limit
 * @param maxNewEntriesFrom    at most one element, the unit that sets it
 * @param maxChainDepth        at most one element, the deepest a formula chain may reach; empty for no limit
 * @param maxChainDepthFrom    at most one element, the unit that sets it
 * @param formulaTimeoutMs     at most one element, the longest a BSJS formula may run; empty for no limit
 * @param formulaTimeoutMsFrom at most one element, the unit that sets it
 * @param retentionDays        the days of history kept
 * @param retentionDaysFrom    at most one element, the unit that sets it
 */
public record HarnessEffectiveSaveFlow(
		@NotNull List<@NotNull HarnessSaveFlowTrack> track,
		@NotNull @Size(max = 1) List<@NotBlank String> trackFrom,
		boolean allOutcomes,
		@NotNull List<@NotNull HarnessSaveFlowScopeOutcome> outcomes,
		int slowMs,
		boolean allForms,
		@NotNull List<@NotBlank String> forms,
		@NotNull @Size(max = 1) List<@NotBlank String> scopeFrom,
		@NotNull @Size(max = 1) List<@NotNull Integer> maxNewEntries,
		@NotNull @Size(max = 1) List<@NotBlank String> maxNewEntriesFrom,
		@NotNull @Size(max = 1) List<@NotNull Integer> maxChainDepth,
		@NotNull @Size(max = 1) List<@NotBlank String> maxChainDepthFrom,
		@NotNull @Size(max = 1) List<@NotNull Integer> formulaTimeoutMs,
		@NotNull @Size(max = 1) List<@NotBlank String> formulaTimeoutMsFrom,
		int retentionDays,
		@NotNull @Size(max = 1) List<@NotBlank String> retentionDaysFrom) {

	/** Requires every component, and copies the lists so the settings cannot change once built. */
	public HarnessEffectiveSaveFlow {
		track = List.copyOf(Objects.requireNonNull(track, "track"));
		trackFrom = List.copyOf(Objects.requireNonNull(trackFrom, "trackFrom"));
		outcomes = List.copyOf(Objects.requireNonNull(outcomes, "outcomes"));
		forms = List.copyOf(Objects.requireNonNull(forms, "forms"));
		scopeFrom = List.copyOf(Objects.requireNonNull(scopeFrom, "scopeFrom"));
		maxNewEntries = List.copyOf(Objects.requireNonNull(maxNewEntries, "maxNewEntries"));
		maxNewEntriesFrom = List.copyOf(Objects.requireNonNull(maxNewEntriesFrom, "maxNewEntriesFrom"));
		maxChainDepth = List.copyOf(Objects.requireNonNull(maxChainDepth, "maxChainDepth"));
		maxChainDepthFrom = List.copyOf(Objects.requireNonNull(maxChainDepthFrom, "maxChainDepthFrom"));
		formulaTimeoutMs = List.copyOf(Objects.requireNonNull(formulaTimeoutMs, "formulaTimeoutMs"));
		formulaTimeoutMsFrom = List.copyOf(Objects.requireNonNull(formulaTimeoutMsFrom, "formulaTimeoutMsFrom"));
		retentionDaysFrom = List.copyOf(Objects.requireNonNull(retentionDaysFrom, "retentionDaysFrom"));
	}

	/**
	 * No outcomes listed with {@code allOutcomes}, no forms with {@code allForms}, and no source for a limit that is
	 * not set.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the parts agree
	 */
	@JsonIgnore
	@AssertTrue(message = "allOutcomes and allForms list nothing, and an unset limit has no source")
	public boolean isPartsConsistent() {
		return (!allOutcomes || outcomes.isEmpty()) && (!allForms || forms.isEmpty())
			&& (!maxNewEntries.isEmpty() || maxNewEntriesFrom.isEmpty())
			&& (!maxChainDepth.isEmpty() || maxChainDepthFrom.isEmpty())
			&& (!formulaTimeoutMs.isEmpty() || formulaTimeoutMsFrom.isEmpty());
	}
}
