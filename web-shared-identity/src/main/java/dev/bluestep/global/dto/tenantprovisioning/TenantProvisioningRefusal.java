package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why web-global refused a tenant-provisioning route (6.38.0), with nothing written. The status is the reason's: 403
 * for who is asking, 404 for something named that is not there, 422 for what was asked, 409 for where a job stands, 503
 * when a namespace or something web-global needs does not answer. A submit the destination refuses after the step-up
 * was spent is not a refusal: it answers the job, {@code REFUSED}, with its reason.
 *
 * <p>Forward binding: a reason a newer web-global adds binds as {@link Reason#UNKNOWN}, which the gateway answers as
 * web-global being unavailable.</p>
 *
 * @param reason  what stands in the way
 * @param message a sentence for the person, naming no key and no secret
 * @param field   the request member at fault ({@code INVALID_REQUEST} and the form reasons)
 * @param id      the namespace, tenant, reseller or job the refusal is about, as given
 */
public record TenantProvisioningRefusal(Reason reason, String message, @Nullable String field, @Nullable String id) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public TenantProvisioningRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public TenantProvisioningRefusal(Reason reason, String message) {
		this(reason, message, null, null);
	}

	/** {@link #field}, as an {@code Optional}. */
	public Optional<String> optField() {
		return Optional.ofNullable(field);
	}

	/** {@link #id}, as an {@code Optional}. */
	public Optional<String> optId() {
		return Optional.ofNullable(id);
	}

	/** One thing that stands in the way, and the status web-global answers it with. */
	public enum Reason {
		/** 403: the acting account is not an enabled true-super, read fresh. */
		NOT_PERMITTED(403),
		/** 403: the acting true-super's own endorsements lack CONSOLE_ACCESS while web-global requires it. */
		CONSOLE_ACCESS_REQUIRED(403),
		/** 403: a write with no step-up ticket, or one web-global no longer honours. */
		STEP_UP_REQUIRED(403),
		/** 403: web-global's Console writes are switched off. */
		WRITES_DISABLED(403),
		/** 422: a member does not hold to the rules ({@link #field} names it). */
		INVALID_REQUEST(422),
		/** 422: the namespace cannot take a create or a copy now ({@link #id}). */
		NAMESPACE_UNAVAILABLE(422),
		/** 404: no tenant has the source id, or web-global knows no namespace for it ({@link #id}). */
		SOURCE_NOT_FOUND(404),
		/** 422: the source cannot be copied from now (its web does not offer the harness's 1.3.0) ({@link #id}). */
		SOURCE_NOT_COPYABLE(422),
		/** 404: no reseller has the key ({@link #id}). */
		RESELLER_NOT_FOUND(404),
		/** 422: the domain prefix is out of shape. */
		DOMAIN_INVALID(422),
		/** 422: the domain prefix is reserved. */
		DOMAIN_RESERVED(422),
		/** 422: the host is in use. */
		DOMAIN_TAKEN(422),
		/** 422: the bootstrap administrator's username breaks web's rule. */
		USERNAME_INVALID(422),
		/** 422: the bootstrap administrator's username is taken in the source. */
		USERNAME_TAKEN(422),
		/** 422: a selected unit is not a unit of the source. */
		UNITS_UNKNOWN(422),
		/** 422: the destination does not have the room (from the preflight). */
		DISK_SPACE_SHORT(422),
		/** 422: an open invitation is already bound to the first administrator's address. */
		INVITEE_INVITE_EXISTS(422),
		/** 422: the first administrator's address belongs to a switched-off account. */
		INVITEE_ACCOUNT_DISABLED(422),
		/** 404: no tenant request has the id (6.64.0; {@link #id}). An older consumer binds it {@link #UNKNOWN}. */
		REQUEST_NOT_FOUND(404),
		/** 409: the tenant request is no longer waiting (6.64.0; {@link #id}). An older consumer binds it {@link #UNKNOWN}. */
		REQUEST_NOT_OPEN(409),
		/** 422: a tenant cannot be set up from the request's starting point yet (6.64.0). */
		STARTING_POINT_UNAVAILABLE(422),
		/** 409: the idempotency key was used before with a different request. */
		IDEMPOTENCY_KEY_REUSED(409),
		/** 404: no provisioning request has the id ({@link #id}). */
		JOB_NOT_FOUND(404),
		/** 409: trash refused: the job is running and not stale long enough. */
		JOB_RUNNING(409),
		/** 409: trash refused: the tenant is live. */
		JOB_FINALIZED(409),
		/** 503: a namespace's web, or something web-global needs, did not answer. */
		UNAVAILABLE(503),
		/** A reason this consumer's contract does not know. Never sent by web-global. */
		UNKNOWN(503);

		private final int status;

		Reason(int status) {
			this.status = status;
		}

		/**
		 * The HTTP status web-global answers this reason with.
		 *
		 * @return the status
		 */
		public int status() {
			return status;
		}

		/**
		 * The reason a wire value names, by exact constant name; anything else is {@link #UNKNOWN}.
		 *
		 * @param name the wire value
		 * @return the reason
		 */
		@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
		public static Reason fromWire(String name) {
			for (Reason reason : values()) {
				if (reason.name().equals(name)) {
					return reason;
				}
			}
			return UNKNOWN;
		}
	}
}
