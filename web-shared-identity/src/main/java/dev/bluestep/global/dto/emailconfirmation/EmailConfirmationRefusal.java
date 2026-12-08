package dev.bluestep.global.dto.emailconfirmation;

import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Why web-global did not mail a confirmation code, or did not take the one typed (6.37.0). Nothing changed.
 *
 * <p>Forward binding: a reason a newer app adds binds as {@link Reason#UNKNOWN}, which the gateway reads as the mail
 * being unavailable.</p>
 *
 * @param reason            what stands in the way
 * @param message           a sentence the person can be shown, naming no address
 * @param retryAfterSeconds how long until a retry can succeed ({@code RESEND_TOO_SOON}, {@code CODE_LIMIT})
 * @param triesLeft         the wrong tries the code has left ({@code CODE_INVALID} after a wrong one)
 */
public record EmailConfirmationRefusal(Reason reason, String message,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer triesLeft) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public EmailConfirmationRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal with neither a wait nor a count. */
	public EmailConfirmationRefusal(Reason reason, String message) {
		this(reason, message, null, null);
	}

	/** {@link #retryAfterSeconds}, as an {@code OptionalLong}. */
	public OptionalLong optRetryAfterSeconds() {
		return retryAfterSeconds == null ? OptionalLong.empty() : OptionalLong.of(retryAfterSeconds);
	}

	/** {@link #triesLeft}, as an {@code OptionalInt}. */
	public OptionalInt optTriesLeft() {
		return triesLeft == null ? OptionalInt.empty() : OptionalInt.of(triesLeft);
	}

	/** One thing that stands in the way, and its status. */
	public enum Reason {
		/** 409: no such account, it is turned off, or it no longer holds the identity named. */
		NOT_LINKED(409),
		/** 409: the account holds no address to confirm. */
		NO_ADDRESS(409),
		/** 409: the address is confirmed already; nothing was sent. */
		ALREADY_CONFIRMED(409),
		/** 429: a code was mailed within the last minute ({@link #retryAfterSeconds}). */
		RESEND_TOO_SOON(429),
		/** 429: the hourly codes, or the relay's limits, are used up ({@link #retryAfterSeconds}). */
		CODE_LIMIT(429),
		/** 422: no live code, a wrong one ({@link #triesLeft}), or the address changed since it was mailed. */
		CODE_INVALID(422),
		/** 422: too many wrong tries; ask for a new code. */
		CODE_LOCKED(422),
		/** 503: the relay is off or did not take it, or no code key is held. */
		MAIL_UNAVAILABLE(503),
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
