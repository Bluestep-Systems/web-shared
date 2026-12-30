package dev.bluestep.global.dto.tenantrequest;

import java.util.Optional;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Why web-global refused a tenant-request route (6.64.0), with nothing written. The status is the reason's
 * ({@link Reason#status()}).
 *
 * <p>Forward binding: a reason a newer web-global adds binds as {@link Reason#UNKNOWN}, which the gateway answers as
 * web-global being unavailable.</p>
 *
 * @param reason            what stands in the way
 * @param message           a sentence for the person, quoting nothing they typed
 * @param field             the request member at fault ({@code INVALID_REQUEST}, {@code TEMPLATE_UNAVAILABLE})
 * @param retryAfterSeconds how long until a retry can succeed ({@code TOO_MANY_ATTEMPTS})
 */
public record TenantRequestRefusal(Reason reason, String message,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String field,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public TenantRequestRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public TenantRequestRefusal(Reason reason, String message) {
		this(reason, message, null, null);
	}

	/** {@link #field}, as an {@code Optional}. */
	public Optional<String> optField() {
		return Optional.ofNullable(field);
	}

	/** {@link #retryAfterSeconds}, as an {@code OptionalLong}. */
	public OptionalLong optRetryAfterSeconds() {
		return retryAfterSeconds == null ? OptionalLong.empty() : OptionalLong.of(retryAfterSeconds);
	}

	/** One thing that stands in the way, and the status web-global answers it with. */
	public enum Reason {
		/** 403: the acting account is not enabled, or a true supers' route was called by someone else. */
		NOT_PERMITTED(403),
		/** 403: the acting true-super's own endorsements lack CONSOLE_ACCESS while web-global requires it. */
		CONSOLE_ACCESS_REQUIRED(403),
		/** 403: web-global's Console writes are switched off (declining). */
		WRITES_DISABLED(403),
		/** 422: an answer is missing or too long ({@link #field} names it). */
		INVALID_REQUEST(422),
		/** 422: the template is not ready. */
		TEMPLATE_UNAVAILABLE(422),
		/** 422: the account has as many open requests as it may. */
		TOO_MANY_OPEN_REQUESTS(422),
		/** 429: too many requests from this account in a day, or from everyone in an hour ({@link #retryAfterSeconds}). */
		TOO_MANY_ATTEMPTS(429),
		/** 404: no request has the id, or it is another account's under {@code /mine}: alike, so ids cannot be probed. */
		REQUEST_NOT_FOUND(404),
		/** 409: the request is no longer {@link TenantRequestStatus#REQUESTED}. */
		REQUEST_NOT_OPEN(409),
		/** 503: asking for a tenant is switched off. */
		TENANT_REQUESTS_OFF(503),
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
