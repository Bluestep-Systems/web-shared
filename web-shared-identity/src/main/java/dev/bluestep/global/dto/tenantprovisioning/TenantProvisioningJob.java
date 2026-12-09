package dev.bluestep.global.dto.tenantprovisioning;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.consoleglobaluser.ConsoleActor;

/**
 * One provisioning request as web-global's registry holds it (6.38.0): what {@code POST /tenant-provisioning/requests},
 * {@code GET /tenant-provisioning/requests/{id}} and {@code POST /tenant-provisioning/requests/{id}/trash} answer. The
 * phase, step, heartbeat and failure are what the destination's web last said; {@link #lastAnswerAt} says when.
 *
 * @param id            the request's id, a UUID; also the job's id in the destination's web
 * @param kind          what it makes
 * @param state         where it stands
 * @param tenantId      the new tenant's id, {@code U<number>}, reserved at submit; the tenant exists only once
 *                      {@code FINALIZED}
 * @param name          the new tenant's organization name
 * @param host          the new tenant's site host, {@code prefix.suffix}
 * @param namespace     where it goes, {@code b6p-NN}
 * @param source        the tenant copied from, {@code U<number>}; absent for the template
 * @param unitCount     how many units a selective copy keeps; 0 otherwise
 * @param phase         the engine's phase
 * @param step          the step within it (a selective copy); absent otherwise
 * @param heartbeatAt   the running worker's last heartbeat; absent until one is written
 * @param stale         whether a running job's heartbeat is older than 90 seconds
 * @param lastAnswerAt  when the destination last answered about this job; absent before it ever did. Old means the
 *                      namespace is not answering
 * @param failure       why it failed or was refused ({@code FAILED}, {@code REFUSED}, kept when {@code TRASHED});
 *                      absent otherwise
 * @param warnings      what a finalized job left undone ({@code FORGE_FORKS_LEFT})
 * @param administrator the first administrator, and what became of them
 * @param createdAt     when the fleet super submitted it
 * @param createdBy     the fleet super who submitted it
 * @param queuedAt      when the destination accepted it; absent while {@code SUBMITTING} or if it was refused
 * @param finishedAt    when it reached {@code DONE}, {@code REFUSED}, {@code FAILED} or {@code TRASHED}; absent before
 * @param trashable     whether a trash would be accepted now
 */
public record TenantProvisioningJob(String id, TenantProvisioningKind kind, TenantProvisioningJobState state,
		String tenantId, String name, String host, String namespace, @Nullable String source, int unitCount,
		TenantProvisioningPhase phase, @Nullable TenantProvisioningStep step, @Nullable OffsetDateTime heartbeatAt,
		boolean stale, @Nullable OffsetDateTime lastAnswerAt, @Nullable TenantProvisioningReason failure,
		List<TenantProvisioningReason> warnings, TenantProvisioningAdministrator administrator, OffsetDateTime createdAt,
		ConsoleActor createdBy, @Nullable OffsetDateTime queuedAt, @Nullable OffsetDateTime finishedAt,
		boolean trashable) {

	/** Requires every non-optional member, and copies the list; an omitted kind or state is UNKNOWN. */
	public TenantProvisioningJob {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(tenantId, "tenantId");
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(host, "host");
		Objects.requireNonNull(namespace, "namespace");
		Objects.requireNonNull(phase, "phase");
		Objects.requireNonNull(administrator, "administrator");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(createdBy, "createdBy");
		kind = kind == null ? TenantProvisioningKind.UNKNOWN : kind;
		state = state == null ? TenantProvisioningJobState.UNKNOWN : state;
		warnings = warnings == null ? List.of() : List.copyOf(warnings);
	}

	/** {@link #source}, as an {@code Optional}. */
	public Optional<String> optSource() {
		return Optional.ofNullable(source);
	}

	/** {@link #step}, as an {@code Optional}. */
	public Optional<TenantProvisioningStep> optStep() {
		return Optional.ofNullable(step);
	}

	/** {@link #heartbeatAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optHeartbeatAt() {
		return Optional.ofNullable(heartbeatAt);
	}

	/** {@link #lastAnswerAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optLastAnswerAt() {
		return Optional.ofNullable(lastAnswerAt);
	}

	/** {@link #failure}, as an {@code Optional}. */
	public Optional<TenantProvisioningReason> optFailure() {
		return Optional.ofNullable(failure);
	}

	/** {@link #queuedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optQueuedAt() {
		return Optional.ofNullable(queuedAt);
	}

	/** {@link #finishedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optFinishedAt() {
		return Optional.ofNullable(finishedAt);
	}
}
