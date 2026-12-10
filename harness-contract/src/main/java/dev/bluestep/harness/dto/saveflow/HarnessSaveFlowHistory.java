package dev.bluestep.harness.dto.saveflow;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * One stored save history (web's {@code SaveFlowView}): the history's own fields and its events, in order. Served to
 * the harness unredacted (its reader is a BlueStep super user). Holds no personal data.
 *
 * @param id            the history's id
 * @param started       when the save started
 * @param unitId        the id of the unit whose settings applied to the save
 * @param actorId       at most one element, the acting user's id; empty when there was none
 * @param trigger       what started the save
 * @param outcome       how it ended
 * @param durationMs    how long the saving took, in whole milliseconds
 * @param continuedFrom at most one element, the history this save carries on when a formula committed mid-way; that
 *                      history may not have been kept
 * @param events        what happened, in order
 */
public record HarnessSaveFlowHistory(
		@NotNull UUID id,
		@NotNull Instant started,
		@NotBlank String unitId,
		@NotNull @Size(max = 1) List<@NotBlank String> actorId,
		@NotNull HarnessSaveTrigger trigger,
		@NotNull HarnessSaveOutcome outcome,
		@PositiveOrZero long durationMs,
		@NotNull @Size(max = 1) List<@NotNull UUID> continuedFrom,
		@NotNull List<@Valid @NotNull HarnessSaveFlowEvent> events) {

	/** Requires every component, and copies the lists so a history cannot change once built. */
	public HarnessSaveFlowHistory {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(started, "started");
		Objects.requireNonNull(unitId, "unitId");
		actorId = List.copyOf(Objects.requireNonNull(actorId, "actorId"));
		Objects.requireNonNull(trigger, "trigger");
		Objects.requireNonNull(outcome, "outcome");
		continuedFrom = List.copyOf(Objects.requireNonNull(continuedFrom, "continuedFrom"));
		events = List.copyOf(Objects.requireNonNull(events, "events"));
	}
}
