package dev.bluestep.global.dto.tenantrequest;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * A person's request for a tenant (6.64.0). It is not a tenant and not a provisioning job: it points at both once they
 * exist. {@link #toString()} prints nothing the person typed.
 *
 * @param id            its id, a UUID
 * @param name          the company or community name the person wants
 * @param startingPoint what the tenant starts from
 * @param template      the template, for {@link TenantStartingPoint#TEMPLATE}
 * @param useFor        what it will be used for
 * @param companyDoes   what the company does
 * @param helpWith      what BlueStep should help with
 * @param note          anything else the person wrote
 * @param status        where it stands
 * @param requestedAt   when it was asked for
 * @param requestedBy   who asked; on the true supers' reads only, never under {@code /mine}
 * @param decidedAt     when it was declined or withdrawn, or its tenant was ready
 * @param declineReason why it was declined, when a reason was given
 * @param jobId         the latest provisioning job, also a failed one; on the true supers' reads only
 * @param tenantId      the tenant, {@code U<number>}, once the request is {@link TenantRequestStatus#ACTIVE}
 * @param host          the tenant's host, once the request is {@link TenantRequestStatus#ACTIVE}
 */
public record TenantRequestView(String id, String name, TenantStartingPoint startingPoint,
		@Nullable TenantTemplateView template, @Nullable String useFor, @Nullable String companyDoes,
		@Nullable String helpWith, @Nullable String note, TenantRequestStatus status, OffsetDateTime requestedAt,
		@Nullable TenantRequester requestedBy, @Nullable OffsetDateTime decidedAt, @Nullable String declineReason,
		@Nullable String jobId, @Nullable String tenantId, @Nullable String host) {

	/** Requires every non-optional member. */
	public TenantRequestView {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(name, "name");
		startingPoint = startingPoint == null ? TenantStartingPoint.UNKNOWN : startingPoint;
		status = status == null ? TenantRequestStatus.UNKNOWN : status;
		Objects.requireNonNull(requestedAt, "requestedAt");
	}

	/** {@link #template}, as an {@code Optional}. */
	public Optional<TenantTemplateView> optTemplate() {
		return Optional.ofNullable(template);
	}

	/** {@link #requestedBy}, as an {@code Optional}. */
	public Optional<TenantRequester> optRequestedBy() {
		return Optional.ofNullable(requestedBy);
	}

	/** {@link #host}, as an {@code Optional}. */
	public Optional<String> optHost() {
		return Optional.ofNullable(host);
	}

	/** {@link #useFor}, as an {@code Optional}. */
	public Optional<String> optUseFor() {
		return Optional.ofNullable(useFor);
	}

	/** {@link #companyDoes}, as an {@code Optional}. */
	public Optional<String> optCompanyDoes() {
		return Optional.ofNullable(companyDoes);
	}

	/** {@link #helpWith}, as an {@code Optional}. */
	public Optional<String> optHelpWith() {
		return Optional.ofNullable(helpWith);
	}

	/** {@link #note}, as an {@code Optional}. */
	public Optional<String> optNote() {
		return Optional.ofNullable(note);
	}

	/** {@link #declineReason}, as an {@code Optional}. */
	public Optional<String> optDeclineReason() {
		return Optional.ofNullable(declineReason);
	}

	/** {@link #jobId}, as an {@code Optional}. */
	public Optional<String> optJobId() {
		return Optional.ofNullable(jobId);
	}

	/** {@link #tenantId}, as an {@code Optional}. */
	public Optional<String> optTenantId() {
		return Optional.ofNullable(tenantId);
	}

	/** {@link #decidedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optDecidedAt() {
		return Optional.ofNullable(decidedAt);
	}

	/** The ids, status and times; what the person and the super typed, redacted. */
	@Override
	public String toString() {
		return "TenantRequestView[id=" + id + ", name=<redacted>, startingPoint=" + startingPoint + ", template="
				+ (template == null ? null : template.id()) + ", useFor=<redacted>, companyDoes=<redacted>"
				+ ", helpWith=<redacted>, note=<redacted>, status=" + status + ", requestedAt=" + requestedAt
				+ ", requestedBy=" + requestedBy + ", decidedAt=" + decidedAt + ", declineReason=<redacted>, jobId="
				+ jobId + ", tenantId=" + tenantId + ", host=" + host + "]";
	}
}
