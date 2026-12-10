package dev.bluestep.harness.dto.saveflow;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

/**
 * One event of a save's history (web's {@code SaveFlowEventView}): one record per kind, ids as web's key text, times in
 * milliseconds from the start of the save. Each kind travels with a {@code type} property naming it, the same name
 * web's GraphQL type and MCP {@code type} carry ({@code "SaveFlowStarted"}, ...), so all three surfaces serve one
 * shape. No event holds personal data: the history keeps field names, never values, and a formula's refusal text only
 * where the unit opted into {@code refusalMessages}.
 *
 * <p>A kind this reader's contract does not know (one added after 1.4.0) binds as {@link Unknown}, so a newer web's
 * history still reads; web never sends {@link Unknown}.</p>
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = HarnessSaveFlowEvent.TYPE,
	defaultImpl = HarnessSaveFlowEvent.Unknown.class)
@JsonSubTypes({
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.Started.class, name = "SaveFlowStarted"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.StepStarted.class, name = "SaveFlowStepStarted"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.StepFinished.class, name = "SaveFlowStepFinished"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.FormulaRan.class, name = "SaveFlowFormulaRan"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.EntryJoined.class, name = "SaveFlowEntryJoined"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.EntryWritten.class, name = "SaveFlowEntryWritten"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.OnDemand.class, name = "SaveFlowOnDemand"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.LimitHit.class, name = "SaveFlowLimitHit"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.Ended.class, name = "SaveFlowEnded"),
	@JsonSubTypes.Type(value = HarnessSaveFlowEvent.Unknown.class, name = "SaveFlowUnknown")})
public sealed interface HarnessSaveFlowEvent {

	/** The property that names an event's kind. */
	String TYPE = "type";

	/**
	 * When the event happened.
	 *
	 * @return milliseconds from the start of the save
	 */
	double atMs();

	/**
	 * The save began.
	 *
	 * @param atMs    always 0
	 * @param actorId at most one element, the acting user's id; empty when there is none
	 * @param trigger what started the save
	 * @param unitId  the id of the unit whose settings applied
	 */
	record Started(
			@PositiveOrZero double atMs,
			@NotNull @Size(max = 1) List<@NotBlank String> actorId,
			@NotNull HarnessSaveTrigger trigger,
			@NotBlank String unitId) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the list. */
		public Started {
			actorId = List.copyOf(Objects.requireNonNull(actorId, "actorId"));
			Objects.requireNonNull(trigger, "trigger");
			Objects.requireNonNull(unitId, "unitId");
		}
	}

	/**
	 * A stage of the save began on a record.
	 *
	 * @param atMs     when
	 * @param step     the stage
	 * @param recordId at most one element, the record's id; empty when it is not shown
	 * @param entries  how many entries the stage works on
	 */
	record StepStarted(
			@PositiveOrZero double atMs,
			@NotNull HarnessSaveStep step,
			@NotNull @Size(max = 1) List<@NotBlank String> recordId,
			@PositiveOrZero int entries) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the list. */
		public StepStarted {
			Objects.requireNonNull(step, "step");
			recordId = List.copyOf(Objects.requireNonNull(recordId, "recordId"));
		}
	}

	/**
	 * A stage of the save ended on a record.
	 *
	 * @param atMs       when
	 * @param step       the stage
	 * @param recordId   at most one element, the record's id; empty when it is not shown
	 * @param entries    how many entries the stage worked on
	 * @param durationMs at most one element, how long it took; empty unless timings were tracked
	 */
	record StepFinished(
			@PositiveOrZero double atMs,
			@NotNull HarnessSaveStep step,
			@NotNull @Size(max = 1) List<@NotBlank String> recordId,
			@PositiveOrZero int entries,
			@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero Double> durationMs) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the lists. */
		public StepFinished {
			Objects.requireNonNull(step, "step");
			recordId = List.copyOf(Objects.requireNonNull(recordId, "recordId"));
			durationMs = List.copyOf(Objects.requireNonNull(durationMs, "durationMs"));
		}
	}

	/**
	 * A formula ran on an entry.
	 *
	 * @param atMs           when it finished
	 * @param formulaId      at most one element, the formula's id; empty for a field formula, or when not shown
	 * @param formulaName    at most one element, the formula's name; empty when it has none, or when not shown
	 * @param kind           which kind of formula
	 * @param entry          the entry it ran on
	 * @param formulaOutcome how the run ended; named apart from {@link Ended#outcome}, a different type, as web's
	 *                       GraphQL names it
	 * @param refusalMessage at most one element, the refusal's text; empty unless it refused and the unit kept the
	 *                       text ({@code refusalMessages})
	 * @param failureClass   at most one element, the class name of the exception that failed it; empty unless it failed
	 * @param durationMs     at most one element, how long it ran; empty unless timings were tracked
	 */
	record FormulaRan(
			@PositiveOrZero double atMs,
			@NotNull @Size(max = 1) List<@NotBlank String> formulaId,
			@NotNull @Size(max = 1) List<@NotNull String> formulaName,
			@NotNull HarnessFormulaKind kind,
			@NotNull @Valid HarnessSaveFlowEntry entry,
			@NotNull HarnessFormulaOutcome formulaOutcome,
			@NotNull @Size(max = 1) List<@NotNull String> refusalMessage,
			@NotNull @Size(max = 1) List<@NotBlank String> failureClass,
			@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero Double> durationMs) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the lists. */
		public FormulaRan {
			formulaId = List.copyOf(Objects.requireNonNull(formulaId, "formulaId"));
			formulaName = List.copyOf(Objects.requireNonNull(formulaName, "formulaName"));
			Objects.requireNonNull(kind, "kind");
			Objects.requireNonNull(entry, "entry");
			Objects.requireNonNull(formulaOutcome, "formulaOutcome");
			refusalMessage = List.copyOf(Objects.requireNonNull(refusalMessage, "refusalMessage"));
			failureClass = List.copyOf(Objects.requireNonNull(failureClass, "failureClass"));
			durationMs = List.copyOf(Objects.requireNonNull(durationMs, "durationMs"));
		}
	}

	/**
	 * What brought an entry into the save: the entry a formula was running on, and that formula.
	 *
	 * @param formulaId at most one element, the formula's id; empty for a field formula, or when not shown
	 * @param entry     the entry the formula ran on
	 */
	record Cause(
			@NotNull @Size(max = 1) List<@NotBlank String> formulaId,
			@NotNull @Valid HarnessSaveFlowEntry entry) {

		/** Requires every component, and copies the list. */
		public Cause {
			formulaId = List.copyOf(Objects.requireNonNull(formulaId, "formulaId"));
			Objects.requireNonNull(entry, "entry");
		}
	}

	/**
	 * An entry joined the save.
	 *
	 * @param atMs        when
	 * @param entry       the entry
	 * @param created     whether the entry is new
	 * @param chainDepth  how far it sits from the entries the caller edited (0 for those)
	 * @param toBeDeleted whether it joined to be deleted
	 * @param cause       at most one element, what brought it in; empty when the caller did
	 */
	record EntryJoined(
			@PositiveOrZero double atMs,
			@NotNull @Valid HarnessSaveFlowEntry entry,
			boolean created,
			@PositiveOrZero int chainDepth,
			boolean toBeDeleted,
			@NotNull @Size(max = 1) List<@Valid @NotNull Cause> cause) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the list. */
		public EntryJoined {
			Objects.requireNonNull(entry, "entry");
			cause = List.copyOf(Objects.requireNonNull(cause, "cause"));
		}
	}

	/**
	 * An entry was stored.
	 *
	 * @param atMs                 when
	 * @param entry                the entry
	 * @param write                which store
	 * @param changedFieldsTracked whether the unit tracked changed fields ({@code changedFields}) for this save
	 * @param changedFields        the names (never the values) of the fields changed; empty when none changed or when
	 *                             not tracked
	 */
	record EntryWritten(
			@PositiveOrZero double atMs,
			@NotNull @Valid HarnessSaveFlowEntry entry,
			@NotNull HarnessSaveWrite write,
			boolean changedFieldsTracked,
			@NotNull List<@NotBlank String> changedFields) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the list. */
		public EntryWritten {
			Objects.requireNonNull(entry, "entry");
			Objects.requireNonNull(write, "write");
			changedFields = List.copyOf(Objects.requireNonNull(changedFields, "changedFields"));
		}

		/**
		 * No field names unless changed fields were tracked.
		 *
		 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
		 *
		 * @return whether the names agree with {@code changedFieldsTracked}
		 */
		@JsonIgnore
		@AssertTrue(message = "changed field names only where changed fields were tracked")
		public boolean isChangedFieldsConsistentWithTracked() {
			return changedFieldsTracked || changedFields.isEmpty();
		}
	}

	/**
	 * An on-demand formula run was queued, or was found to repeat one already queued.
	 *
	 * @param atMs         when
	 * @param formulaId    at most one element, the formula's id; empty when not shown
	 * @param entry        the entry it will run on
	 * @param scheduledFor at most one element, when it is to run; empty for as soon as the save lands
	 * @param deduplicated whether it repeats a run the save already queued, and will run once
	 */
	record OnDemand(
			@PositiveOrZero double atMs,
			@NotNull @Size(max = 1) List<@NotBlank String> formulaId,
			@NotNull @Valid HarnessSaveFlowEntry entry,
			@NotNull @Size(max = 1) List<@NotNull Instant> scheduledFor,
			boolean deduplicated) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the lists. */
		public OnDemand {
			formulaId = List.copyOf(Objects.requireNonNull(formulaId, "formulaId"));
			Objects.requireNonNull(entry, "entry");
			scheduledFor = List.copyOf(Objects.requireNonNull(scheduledFor, "scheduledFor"));
		}
	}

	/**
	 * The save passed one of its limits and was refused.
	 *
	 * @param atMs  when
	 * @param limit which limit
	 * @param value the limit's value
	 */
	record LimitHit(
			@PositiveOrZero double atMs,
			@NotNull HarnessSaveFlowLimit limit,
			int value) implements HarnessSaveFlowEvent {

		/** Requires the limit. */
		public LimitHit {
			Objects.requireNonNull(limit, "limit");
		}
	}

	/**
	 * The save ended.
	 *
	 * @param atMs           when
	 * @param outcome        how it ended
	 * @param durationMs     at most one element, how long it took; empty unless timings were tracked
	 * @param refusalMessage at most one element, the first message that refused it; empty unless it was refused
	 */
	record Ended(
			@PositiveOrZero double atMs,
			@NotNull HarnessSaveOutcome outcome,
			@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero Double> durationMs,
			@NotNull @Size(max = 1) List<@NotNull String> refusalMessage) implements HarnessSaveFlowEvent {

		/** Requires every component, and copies the lists. */
		public Ended {
			Objects.requireNonNull(outcome, "outcome");
			durationMs = List.copyOf(Objects.requireNonNull(durationMs, "durationMs"));
			refusalMessage = List.copyOf(Objects.requireNonNull(refusalMessage, "refusalMessage"));
		}
	}

	/**
	 * An event of a kind this reader's contract does not know, from a newer web: only its time is read, the rest is
	 * ignored. Never sent by web; a reader shows it as "an event this client cannot show".
	 *
	 * @param atMs when, or 0 when the event carried no time
	 */
	@JsonIgnoreProperties(ignoreUnknown = true)
	record Unknown(double atMs) implements HarnessSaveFlowEvent {

		/**
		 * Binds an unknown event from what it carries: a missing or null time reads as 0, so one event without a time
		 * never fails the history around it.
		 *
		 * @param atMs when, if the event said
		 * @return the placeholder
		 */
		@JsonCreator
		static Unknown of(@JsonProperty("atMs") @Nullable Double atMs) {
			return new Unknown(atMs == null ? 0 : atMs);
		}
	}
}
