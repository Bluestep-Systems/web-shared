package dev.bluestep.global.dto.signup;

import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Why web-global did not start or complete a sign-up (6.56.0). Nothing was written but a wrong try. The status is the
 * reason's ({@link Reason#status()}).
 *
 * <p>Forward binding: a reason a newer app adds binds as {@link Reason#UNKNOWN}, which the gateway answers as sign-up
 * being unavailable.</p>
 *
 * @param reason            what stands in the way
 * @param message           a sentence for the person, naming no account and no address
 * @param retryAfterSeconds how long until a retry can succeed ({@code HASHING_BUSY}, {@code RATE_LIMITED})
 * @param minLength         the shortest password allowed ({@code PASSWORD_TOO_SHORT})
 */
public record SignUpRefusal(Reason reason, String message,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer minLength) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public SignUpRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public SignUpRefusal(Reason reason, String message) {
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
		/** 422, the request only: not one plain address. It says nothing of whether the address has an account. */
		EMAIL_INVALID(422),
		/**
		 * 422: no code asked for, an expired, spent or locked code, a wrong one, or an address an account already holds
		 * confirmed: all alike, so nothing says whether the address has an account.
		 */
		CODE_INVALID(422),
		/** 422: a first or last name blank once trimmed, or too long. Checked before the code. */
		NAME_INVALID(422),
		/**
		 * 422: a username outside {@link SignUpCompletionRequest#USERNAME_PATTERN}. Checked before the code.
		 */
		USERNAME_INVALID(422),
		/** 422: shorter than {@link #minLength} characters; checked before the code, so it says nothing of it. */
		PASSWORD_TOO_SHORT(422),
		/** 422: the password is too easy to guess (checked once the code is right). The message names no breach. */
		PASSWORD_REJECTED(422),
		/**
		 * 409: another account holds that username, case ignored (checked once the code is right). The code is not
		 * spent: the person picks another username and sends again.
		 */
		USERNAME_TAKEN(409),
		/**
		 * 409, a provider completion only (6.60.0): an account already carries the identity the request names. The code
		 * is ended; that person signs in instead. An older consumer binds it {@link #UNKNOWN}.
		 */
		IDENTITY_LINKED(409),
		/** 429: web-global's password hashing is saturated; the code is not spent ({@link #retryAfterSeconds}). */
		HASHING_BUSY(429),
		/**
		 * 429, a start only: too many sign-ups were started across web-global's replicas in the last minutes, or the
		 * replica's mail queue is full ({@link #retryAfterSeconds}). Decided before the address is looked at, so every
		 * address is answered alike. Nothing is mailed. An older consumer binds it {@link #UNKNOWN}.
		 */
		RATE_LIMITED(429),
		/** 503: sign-up is switched off, or the relay or the code key is not in place. */
		SIGN_UP_UNAVAILABLE(503),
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
