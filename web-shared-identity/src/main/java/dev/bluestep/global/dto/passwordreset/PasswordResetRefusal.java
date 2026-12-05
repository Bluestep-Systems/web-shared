package dev.bluestep.global.dto.passwordreset;

import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Why web-global did not complete a reset (6.33.0). Nothing was written but a wrong try. The status is the reason's
 * ({@link Reason#status()}).
 *
 * <p>Forward binding: a reason a newer app adds binds as {@link Reason#UNKNOWN}, which the gateway answers as web-global
 * being unavailable.</p>
 *
 * @param reason            what stands in the way
 * @param message           a sentence for the person, naming no account and no address
 * @param retryAfterSeconds how long until a retry can succeed ({@code HASHING_BUSY})
 * @param minLength         the shortest password allowed ({@code PASSWORD_TOO_SHORT})
 */
public record PasswordResetRefusal(Reason reason, String message,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer minLength) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public PasswordResetRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public PasswordResetRefusal(Reason reason, String message) {
		this(reason, message, null, null);
	}

	/** {@link #retryAfterSeconds}, as an {@code OptionalLong}. */
	public OptionalLong optRetryAfterSeconds() {
		return retryAfterSeconds == null ? OptionalLong.empty() : OptionalLong.of(retryAfterSeconds);
	}

	/** {@link #minLength}, as an {@code OptionalInt}. */
	public OptionalInt optMinLength() {
		return minLength == null ? OptionalInt.empty() : OptionalInt.of(minLength);
	}

	/** One thing that stands in the way, and its status. */
	public enum Reason {
		/**
		 * 422: no such login, no code asked for, an expired or spent code, or a wrong one: all alike, so nothing says
		 * whether the login names an account.
		 */
		CODE_INVALID(422),
		/** 422: too many wrong codes; ask for a new one. */
		RESET_LOCKED(422),
		/** 422: shorter than {@link #minLength} characters; checked first, so it says nothing of the code. */
		PASSWORD_TOO_SHORT(422),
		/** 422: the new password is too easy to guess (checked once the code is right). The message names no breach. */
		PASSWORD_REJECTED(422),
		/** 429: web-global's password hashing is saturated; the code is not spent ({@link #retryAfterSeconds}). */
		HASHING_BUSY(429),
		/** 503: the reset is switched off, or the relay or the code key is not in place. */
		RESET_UNAVAILABLE(503),
		/** A reason this consumer's contract does not know. Never sent by the app. */
		UNKNOWN(503);

		private final int status;

		Reason(int status) {
			this.status = status;
		}

		/** The HTTP status web-global answers this reason with. */
		public int status() {
			return status;
		}

		/** The reason a wire value names, by exact constant name; anything else is {@link #UNKNOWN}. */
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
