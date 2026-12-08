package dev.bluestep.harness.dto.tenantprovisioning;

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
 * One provisioning job as web's destination namespace holds it (1.3.0): in a submit's answer and in the status
 * operation's. web keeps a job's row after it ends: a FAILED row until it is trashed (its half-made schema needs it), FINALIZED
 * and TRASHED rows for 30 days. So an id it does not know was never submitted here, or ended well over 30 days ago.
 *
 * <p>State and content agree ({@link #isContentConsistentWithState()}):</p>
 * <ul>
 *   <li>{@code QUEUED}: not started, not finished, no failure, no warnings, not stale;</li>
 *   <li>{@code RUNNING}: started, not finished, no failure, no warnings;</li>
 *   <li>{@code FINALIZED}: finished, no failure, not stale (warnings allowed);</li>
 *   <li>{@code FAILED}: finished, one failure, no warnings, not stale;</li>
 *   <li>{@code TRASHED}: finished, no warnings, not stale (the failure that led to it, if any, kept).</li>
 * </ul>
 * Every time is UTC, ISO-8601 with a {@code Z} ({@link #INSTANT_PATTERN}).
 *
 * @param requestId   web-global's request id, the job's id
 * @param kind        what the job makes; UNKNOWN only as a reader's binding of a newer one
 * @param tenant      the new tenant's id, {@code U<number>}, reserved by web-global at submit (a selective copy too)
 * @param source      at most one element: the tenant copied from; empty for {@code TEMPLATE}
 * @param state       where it stands; UNKNOWN only as a reader's binding of a newer one
 * @param phase       where it is in its engine's phases
 * @param step        at most one element: where a selective copy is within its phase; empty otherwise
 * @param queuedAt    when the job was queued (its row written)
 * @param startedAt   at most one element: when a worker first took it; empty while {@code QUEUED}
 * @param heartbeatAt at most one element: the running worker's last heartbeat; empty until a worker writes one
 * @param stale       {@code RUNNING} only: whether the heartbeat is older than 90 seconds, so no worker is moving it
 * @param updatedAt   when web last changed the job
 * @param finishedAt  at most one element: when it was finalized, failed or trashed; empty before
 * @param failure     at most one element: why it failed; present when {@code FAILED}, kept when {@code TRASHED}
 * @param warnings    {@code FINALIZED} only: what it left undone
 */
public record HarnessProvisioningJob(
		@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String requestId,
		@NotNull HarnessProvisioningKind kind,
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String> source,
		@NotNull HarnessJobState state,
		@NotNull @Valid HarnessJobPhase phase,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessJobStep> step,
		@NotNull @Pattern(regexp = INSTANT_PATTERN) String queuedAt,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = INSTANT_PATTERN) String> startedAt,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = INSTANT_PATTERN) String> heartbeatAt,
		boolean stale,
		@NotNull @Pattern(regexp = INSTANT_PATTERN) String updatedAt,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = INSTANT_PATTERN) String> finishedAt,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessJobFailure> failure,
		@NotNull List<@Valid @NotNull HarnessJobWarning> warnings) {

	/** An instant on this wire: UTC, ISO-8601, seconds required, up to nine fraction digits, ending {@code Z}. */
	public static final String INSTANT_PATTERN = "^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}(\\.[0-9]{1,9})?Z$";

	/** Requires every component, and copies the lists. */
	public HarnessProvisioningJob {
		Objects.requireNonNull(requestId, "requestId");
		Objects.requireNonNull(kind, "kind");
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		Objects.requireNonNull(phase, "phase");
		Objects.requireNonNull(queuedAt, "queuedAt");
		Objects.requireNonNull(updatedAt, "updatedAt");
		source = List.copyOf(source);
		step = List.copyOf(step);
		startedAt = List.copyOf(startedAt);
		heartbeatAt = List.copyOf(heartbeatAt);
		finishedAt = List.copyOf(finishedAt);
		failure = List.copyOf(failure);
		warnings = List.copyOf(warnings);
	}

	/**
	 * Whether the content agrees with the state and the kind ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the job's content must agree with its state and kind")
	public boolean isContentConsistentWithState() {
		boolean sourceAgrees = switch (kind) {
			case TEMPLATE -> source.isEmpty();
			case WHOLE_COPY, SELECTIVE_COPY -> source.size() == 1;
			case UNKNOWN -> true;
		};
		boolean finished = finishedAt.size() == 1;
		boolean stateAgrees = switch (state) {
			case QUEUED -> startedAt.isEmpty() && !finished && failure.isEmpty() && warnings.isEmpty() && !stale;
			case RUNNING -> startedAt.size() == 1 && !finished && failure.isEmpty() && warnings.isEmpty();
			case FINALIZED -> finished && failure.isEmpty() && !stale;
			case FAILED -> finished && failure.size() == 1 && warnings.isEmpty() && !stale;
			case TRASHED -> finished && warnings.isEmpty() && !stale;
			case UNKNOWN -> true;
		};
		return sourceAgrees && stateAgrees;
	}
}
