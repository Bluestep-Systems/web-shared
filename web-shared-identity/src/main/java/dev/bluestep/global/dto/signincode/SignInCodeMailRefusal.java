package dev.bluestep.global.dto.signincode;

import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Why web-global did not mail a sign-in code (6.33.0). Nothing was sent.
 *
 * <p>Forward binding: a reason a newer app adds binds as {@link Reason#UNKNOWN}, which the gateway reads as the mail
 * being unavailable.</p>
 *
 * @param reason            what stands in the way
 * @param message           a sentence for a log line, naming no address
 * @param retryAfterSeconds how long until a retry can succeed ({@code RATE_LIMITED})
 */
public record SignInCodeMailRefusal(Reason reason, String message,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public SignInCodeMailRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** {@link #retryAfterSeconds}, as an {@code OptionalLong}. */
	public OptionalLong optRetryAfterSeconds() {
		return retryAfterSeconds == null ? OptionalLong.empty() : OptionalLong.of(retryAfterSeconds);
	}

	/** One thing that stands in the way, and its status. */
	public enum Reason {
		/** 409: no such account, it is turned off, or it holds no address. */
		NO_ADDRESS(409),
		/** 429: the relay's limits for this address or template are reached ({@link #retryAfterSeconds}). */
		RATE_LIMITED(429),
		/** 503: the relay is off or did not take it, or web-global's switch is off. */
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
