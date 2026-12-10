package dev.bluestep.harness.dto.saveflow;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/save-flow/{tenantId}/histories} (1.4.0): which of a tenant's save histories to list,
 * and which page (web's {@code SaveFlowFilter} and {@code SaveFlowConnection.Page}). A read, so no acting user. The
 * tenant is the path's, never the body's. Every filter left empty matches every save.
 *
 * <p>web reads through the same service as its own GraphQL {@code saveFlows}, so its bounds hold here too: newest
 * first, at most {@value #MAX_FIRST} a page, a subtree of at most 500 units with {@code includeSubUnits} (larger is
 * refused, never cut short).</p>
 *
 * @param unitId          at most one element, the unit whose settings applied to the saves; empty for the tenant's
 *                        root unit
 * @param includeSubUnits whether saves of the units below it count too
 * @param entryId         at most one element: only saves that touched this entry
 * @param outcome         at most one element: only saves that ended so
 * @param trigger         at most one element: only saves started so
 * @param since           at most one element: only saves started at or after this
 * @param until           at most one element: only saves started before this; after {@code since} when both are set
 * @param minDurationMs   at most one element: only saves that took at least this long
 * @param first           at most one element, the page size from 0 to {@value #MAX_FIRST}; empty for web's default,
 *                        {@value #DEFAULT_FIRST}
 * @param after           at most one element, a cursor web issued, to resume after; empty to start at the newest
 */
public record HarnessSaveFlowListRequest(
		@NotNull @Size(max = 1) List<@NotBlank String> unitId,
		boolean includeSubUnits,
		@NotNull @Size(max = 1) List<@NotBlank String> entryId,
		@NotNull @Size(max = 1) List<@NotNull HarnessSaveOutcome> outcome,
		@NotNull @Size(max = 1) List<@NotNull HarnessSaveTrigger> trigger,
		@NotNull @Size(max = 1) List<@NotNull Instant> since,
		@NotNull @Size(max = 1) List<@NotNull Instant> until,
		@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero Long> minDurationMs,
		@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero @Max(MAX_FIRST) Integer> first,
		@NotNull @Size(max = 1) List<@NotBlank String> after) {

	/** The page size when the request names none (web's {@code SaveFlowConnection.DEFAULT_FIRST}). */
	public static final int DEFAULT_FIRST = 25;

	/** The largest page (web's {@code SaveFlowConnection.MAX_FIRST}). */
	public static final int MAX_FIRST = 100;

	/** Requires every component, and copies the lists so a request cannot change once built. */
	public HarnessSaveFlowListRequest {
		unitId = List.copyOf(Objects.requireNonNull(unitId, "unitId"));
		entryId = List.copyOf(Objects.requireNonNull(entryId, "entryId"));
		outcome = List.copyOf(Objects.requireNonNull(outcome, "outcome"));
		trigger = List.copyOf(Objects.requireNonNull(trigger, "trigger"));
		since = List.copyOf(Objects.requireNonNull(since, "since"));
		until = List.copyOf(Objects.requireNonNull(until, "until"));
		minDurationMs = List.copyOf(Objects.requireNonNull(minDurationMs, "minDurationMs"));
		first = List.copyOf(Objects.requireNonNull(first, "first"));
		after = List.copyOf(Objects.requireNonNull(after, "after"));
	}

	/**
	 * The first page of every save of the tenant's root unit, at web's default size.
	 *
	 * @return the request
	 */
	public static HarnessSaveFlowListRequest rootUnit() {
		return new HarnessSaveFlowListRequest(List.of(), false, List.of(), List.of(), List.of(), List.of(), List.of(),
			List.of(), List.of(), List.of());
	}

	/**
	 * {@code since} comes before {@code until} when both are set, as web's filter requires.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the window is ordered
	 */
	@JsonIgnore
	@AssertTrue(message = "since must be before until")
	public boolean isWindowOrdered() {
		return since.isEmpty() || until.isEmpty() || since.getFirst().isBefore(until.getFirst());
	}

	/**
	 * No filter value this contract does not know: {@link HarnessSaveTrigger#UNRECOGNIZED} and
	 * {@link HarnessSaveOutcome#UNKNOWN} are readers' bindings of a newer web's values, never something to ask for.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether every enum filter value is one web knows
	 */
	@JsonIgnore
	@AssertTrue(message = "a filter value is one this contract does not know")
	public boolean isFiltersKnown() {
		return !trigger.contains(HarnessSaveTrigger.UNRECOGNIZED) && !outcome.contains(HarnessSaveOutcome.UNKNOWN);
	}
}
