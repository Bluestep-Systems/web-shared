package dev.bluestep.global.dto.myaccount;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Why web-global refused one of the acting account's own changes (6.33.0, CU-1k5g91btxz7): the password change, the
 * profile change, the email change and its confirmation. Nothing was written. The status is the reason's
 * ({@link Reason#status()}); a missing or disabled account stays {@link MyAccountRefusal} {@code ACCOUNT_DISABLED}.
 *
 * <p>Forward binding, as {@link MyAccountRefusal}'s: a reason a newer app adds binds as {@link Reason#UNKNOWN}, which the
 * gateway answers as web-global being unavailable.</p>
 *
 * @param reason            what stands in the way
 * @param message           a sentence for the person, naming no other account, no address and no secret
 * @param field             the request member at fault ({@code INVALID_REQUEST})
 * @param retryAfterSeconds how long until a retry can succeed ({@code RESEND_TOO_SOON}, {@code CODE_LIMIT},
 *                          {@code HASHING_BUSY})
 * @param attemptsLeft      the wrong codes the pending email change can still take ({@code CODE_INVALID})
 * @param minLength         the shortest password allowed ({@code PASSWORD_TOO_SHORT})
 */
public record MyAccountWriteRefusal(Reason reason, String message,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String field,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer attemptsLeft,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer minLength) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public MyAccountWriteRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public MyAccountWriteRefusal(Reason reason, String message) {
		this(reason, message, null, null, null, null);
	}

	/** {@code INVALID_REQUEST} on {@code field}. */
	public static MyAccountWriteRefusal invalid(String field, String message) {
		return new MyAccountWriteRefusal(Reason.INVALID_REQUEST, message, field, null, null, null);
	}

	/** A refusal a retry after {@code seconds} can get past. */
	public static MyAccountWriteRefusal retryAfter(Reason reason, String message, long seconds) {
		return new MyAccountWriteRefusal(reason, message, null, seconds, null, null);
	}

	/** {@link #field}, as an {@code Optional}. */
	public Optional<String> optField() {
		return Optional.ofNullable(field);
	}

	/** {@link #retryAfterSeconds}, as an {@code OptionalLong}. */
	public OptionalLong optRetryAfterSeconds() {
		return retryAfterSeconds == null ? OptionalLong.empty() : OptionalLong.of(retryAfterSeconds);
	}

	/** {@link #attemptsLeft}, as an {@code OptionalInt}. */
	public OptionalInt optAttemptsLeft() {
		return attemptsLeft == null ? OptionalInt.empty() : OptionalInt.of(attemptsLeft);
	}

	/** {@link #minLength}, as an {@code OptionalInt}. */
	public OptionalInt optMinLength() {
		return minLength == null ? OptionalInt.empty() : OptionalInt.of(minLength);
	}

	/** One thing that stands in the way, and the status web-global answers it with. */
	public enum Reason {
		/**
		 * 403: no step-up ticket, or one web-global no longer honours (unknown, expired, another account's, used up, or
		 * issued before the account's password changed).
		 */
		STEP_UP_REQUIRED(403),
		/** 503: this change is switched off ({@code global.self-service.*}), or what it needs is not in place. */
		SELF_SERVICE_OFF(503),
		/** 422: the new password is shorter than {@link #minLength} characters. */
		PASSWORD_TOO_SHORT(422),
		/** 422: the new password is too easy to guess. The message names no breach. */
		PASSWORD_REJECTED(422),
		/** 422: the new password is the current one. */
		PASSWORD_UNCHANGED(422),
		/**
		 * 422: this account has a linked single sign-on identity, so it signs in through that and holds no password it
		 * can change here (ruling 40). Unlinking the identity brings passwords back.
		 */
		SSO_REQUIRED(422),
		/**
		 * 422: this account signs in only through its required single sign-on (a fleet super: ruling 39), so it may not
		 * set a first password. One it already holds can still be changed.
		 */
		PASSWORD_NOT_ALLOWED(422),
		/** 422: this account's address must stay in its required domain (a fleet super's: ruling 39). */
		EMAIL_DOMAIN_REQUIRED(422),
		/** 429: web-global's password hashing is saturated; nothing was written ({@link #retryAfterSeconds}). */
		HASHING_BUSY(429),
		/** 409: the account changed since it was read (its version or its credential counter moved). */
		VERSION_MISMATCH(409),
		/** 409: another account holds that username, case ignored. */
		USERNAME_TAKEN(409),
		/**
		 * 409: another account, or a live invitation, holds that address, case ignored. Answered at the confirmation
		 * only, once the person has proven the mailbox, so starting a change says nothing about other accounts.
		 */
		EMAIL_TAKEN(409),
		/** 422: a member does not read ({@link #field}). */
		INVALID_REQUEST(422),
		/** 422: no pending email change, an expired one, or a wrong code ({@link #attemptsLeft}). */
		CODE_INVALID(422),
		/** 422: too many wrong codes; ask for the email change again. */
		CODE_LOCKED(422),
		/** 429: the last code went less than a minute ago ({@link #retryAfterSeconds}). */
		RESEND_TOO_SOON(429),
		/** 429: this account's codes for the hour are used up ({@link #retryAfterSeconds}). */
		CODE_LIMIT(429),
		/** 503: the mail relay did not take the code; nothing is pending. */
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
