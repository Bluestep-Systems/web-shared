package dev.bluestep.global.dto.globaluserinvite;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Why web-global refused an invitation route (6.23.0), with nothing written but this: a single sign-on ticket presented
 * to {@code sso-acceptances} is spent on every refusal a retry could not change ({@code EMAIL_UNVERIFIED},
 * {@code EMAIL_TAKEN}, {@code IDENTITY_LINKED}, {@code USERNAME_TAKEN}, every {@code INVITE_*}) and kept on
 * {@code TENANT_UNAVAILABLE} and {@code ENDORSEMENTS_UNAVAILABLE} ({@link Reason#spendsTicket()}; see
 * {@link GlobalUserInvitationSsoAcceptRequest}). The status is the reason's: 403 for who is asking, 422 for what was asked, 409 for where
 * the invitation or the names stand, 503 when something web-global needs cannot answer. A plain 404 (no body) is an
 * invitation id the Console named that no invitation carries; a 404 with a body is the contract's not-served.
 *
 * <p>Forward binding: a reason a newer web-global adds binds as {@link Reason#UNKNOWN}, which the gateway answers as
 * web-global being unavailable.</p>
 *
 * @param reason  what stands in the way
 * @param message a sentence for the person, naming no key and no secret
 * @param id      the organization or reseller the refusal is about ({@code ORGANIZATION_NOT_FOUND},
 *                {@code RESELLER_NOT_FOUND}, {@code ADMINISTRATOR_GRANT_UNAVAILABLE}): the first one, as given
 * @param field   the request member at fault ({@code INVALID_REQUEST})
 * @param max     the most allowed ({@code EXPIRY_TOO_LONG}: seconds)
 * @param retryAfterSeconds 6.30.0: how long until a retry can succeed ({@code RESEND_TOO_SOON}, {@code CODE_LIMIT},
 *                {@code TEXT_LIMIT})
 * @param attemptsLeft 6.30.0: the wrong codes the invitation can still take, email and phone together
 *                ({@code CODE_INVALID})
 * @param minLength 6.30.0: the shortest password allowed ({@code PASSWORD_TOO_SHORT})
 *
 * <p>6.30.0 (CU-1k5g91btxjk) adds the reasons the two proofs, the confirmation and the bound address bring, and the
 * three members after {@code max}, each left off the wire when absent.</p>
 */
public record GlobalUserInviteRefusal(Reason reason, String message, @Nullable String id, @Nullable String field,
		@Nullable Long max,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Long retryAfterSeconds,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer attemptsLeft,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer minLength) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public GlobalUserInviteRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public GlobalUserInviteRefusal(Reason reason, String message) {
		this(reason, message, null, null, null, null, null, null);
	}

	/** The 6.23.0 refusal: none of 6.30.0's members. */
	public GlobalUserInviteRefusal(Reason reason, String message, @Nullable String id, @Nullable String field,
			@Nullable Long max) {
		this(reason, message, id, field, max, null, null, null);
	}

	/** A refusal a retry after {@code seconds} can get past ({@code RESEND_TOO_SOON}, {@code CODE_LIMIT}, {@code TEXT_LIMIT}). */
	public static GlobalUserInviteRefusal retryAfter(Reason reason, String message, long seconds) {
		return new GlobalUserInviteRefusal(reason, message, null, null, null, seconds, null, null);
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

	/** {@link #id}, as an {@code Optional}. */
	public Optional<String> optId() {
		return Optional.ofNullable(id);
	}

	/** {@link #field}, as an {@code Optional}. */
	public Optional<String> optField() {
		return Optional.ofNullable(field);
	}

	/** {@link #max}, as an {@code Optional}. */
	public OptionalLong optMax() {
		return max == null ? OptionalLong.empty() : OptionalLong.of(max);
	}

	/** One thing that stands in the way, and the status web-global answers it with. */
	public enum Reason {
		/** 403: the acting account is not an enabled true-super, read fresh. */
		NOT_PERMITTED(403),
		/** 403: the acting true-super's own endorsements lack CONSOLE_ACCESS while web-global requires it. */
		CONSOLE_ACCESS_REQUIRED(403),
		/** 403: no step-up ticket, or one web-global no longer honours. */
		STEP_UP_REQUIRED(403),
		/** 403: web-global's Console writes are switched off ({@code global.console-writes.enabled}). */
		WRITES_DISABLED(403),
		/** 403: endorsements were asked for and the acting account's own, read fresh, lack ENDORSE. */
		ENDORSE_REQUIRED(403),
		/** 503: the acting account's endorsements cannot be read safely (no key, or they do not decrypt). */
		ENDORSEMENTS_UNAVAILABLE(503),
		/** 422: an endorsement id is not in the catalog. */
		UNKNOWN_ENDORSEMENT(422),
		/** 422: a super's invitation was asked never to expire. */
		EXPIRY_REQUIRED(422),
		/** 422: a super's invitation was asked to live longer than {@link #max} seconds. */
		EXPIRY_TOO_LONG(422),
		/** 422: a member does not hold to the rules ({@link #field} names it). */
		INVALID_REQUEST(422),
		/** 422: no reseller carries the key ({@link #id}). */
		RESELLER_NOT_FOUND(422),
		/** 422: no organization carries the tenant id ({@link #id}). */
		ORGANIZATION_NOT_FOUND(422),
		/**
		 * 422: an organization the account is to administer ({@link #id}, the first) has a tenant web that cannot take
		 * the grant now (it predates the harness's 1.1.0, or cannot be reached).
		 */
		ADMINISTRATOR_GRANT_UNAVAILABLE(422),
		/** 409: the secret opens no invitation. */
		INVITE_INVALID(409),
		/** 409: the invitation's link already made its account. */
		INVITE_USED(409),
		/**
		 * 409: the invitation was withdrawn, or its inviter no longer stands behind it (no longer an enabled true-super,
		 * without CONSOLE_ACCESS while web-global requires it, or gone), or web-global's Console writes are off.
		 */
		INVITE_REVOKED(409),
		/** 409: the invitation's link has expired. */
		INVITE_EXPIRED(409),
		/** 409: too many wrong codes locked the invitation. */
		INVITE_LOCKED(409),
		/** 409: the username belongs to an account, case ignored. */
		USERNAME_TAKEN(409),
		/** 409: the address belongs to an account, case ignored. */
		EMAIL_TAKEN(409),
		/** 409: the provider identity is already linked to an account. */
		IDENTITY_LINKED(409),
		/** 409: the provider verified no address for the identity (an empty {@code email}); the ticket is spent. */
		EMAIL_UNVERIFIED(409),
		/** 409: no live ticket: none, spent, lapsed, or for another provider. */
		TICKET_EXPIRED(409),
		/** 503: a tenant the account is to administer could not take the grant; nothing was made, the link still works. */
		TENANT_UNAVAILABLE(503),
		/** 422 (6.30.0): a toll-free, premium or N11 number: never a mobile, and the classic SMS-pumping targets. */
		PHONE_NOT_ALLOWED(422),
		/** 422 (6.30.0): the address is not in the domain the invite policy binds this kind to. */
		EMAIL_DOMAIN_REQUIRED(422),
		/**
		 * 503 (6.30.0): a true-super's invitation while web-global holds no BlueStep sign-in tenant: refused closed.
		 * Named {@value #LEGACY_TRUE_SUPER_SSO_UNCONFIGURED} before 6.51.0 (the true-super rename): written by that name
		 * still ({@link #wire()}), since a gateway before 6.51.0 binds only it, and read by either.
		 */
		TRUE_SUPER_SSO_UNCONFIGURED(503),
		/** 503 (6.30.0): an invitation needing a phone proof while texts are switched off: one that could not finish. */
		TEXTS_UNAVAILABLE(503),
		/** 409 (6.30.0): another live invitation is bound to this address. Correct or revoke that one. */
		INVITE_EXISTS(409),
		/** 409 (6.30.0): a correction after the account was made: revoke it and make another. */
		INVITE_AWAITING_CONFIRMATION(409),
		/** 409 (6.30.0): the phone is already proven. */
		PHONE_PROVEN(409),
		/** 409 (6.30.0): this invitation needs no phone proof (a true-super's). */
		PHONE_NOT_NEEDED(409),
		/** 409 (6.30.0): the mailed-code email proof needs the phone proven first. */
		PHONE_UNPROVEN(409),
		/**
		 * 429 (6.30.0): the last code for this invitation went less than a minute ago ({@link #retryAfterSeconds}); from
		 * 6.35.0 also the last mail of its link.
		 */
		RESEND_TOO_SOON(429),
		/** 429 (6.30.0): this invitation's codes for the hour are used up ({@link #retryAfterSeconds}). */
		CODE_LIMIT(429),
		/**
		 * 429 (6.30.0): a daily text cap is reached: the inviter's, the number's or the fleet's, one reason so a pumping
		 * attempt learns nothing about which ({@link #retryAfterSeconds}).
		 */
		TEXT_LIMIT(429),
		/** 503 (6.30.0): the text service refused the text or did not answer; the send still counts. */
		TEXT_UNAVAILABLE(503),
		/** 503 (6.30.0): the mail relay is not available; the send still counts. */
		MAIL_UNAVAILABLE(503),
		/** 422 (6.30.0): a wrong code ({@link #attemptsLeft}). */
		CODE_INVALID(422),
		/** 409 (6.30.0): no live code: none sent, lapsed, or voided by a correction. */
		CODE_EXPIRED(409),
		/** 422 (6.30.0): the password is too short ({@link #minLength}). */
		PASSWORD_TOO_SHORT(422),
		/** 409 (6.30.0): the provider's verified address is not the bound one; the ticket is spent. */
		EMAIL_MISMATCH(409),
		/** 409 (6.30.0): the invitation requires a sign-in tenant the token is not from; the ticket is spent. */
		WRONG_TENANT(409),
		/** 409 (6.30.0): the email is already proven; a ticket is spent. */
		EMAIL_PROVEN(409),
		/**
		 * 409 (6.30.0): the mailed-code email proof on an invitation whose policy requires a sign-in (a true-super's:
		 * single sign-on in BlueStep's own tenant only).
		 */
		SIGN_IN_REQUIRED(409),
		/** 409 (6.30.0): a confirmation before every proof is done. */
		NOT_AWAITING_CONFIRMATION(409),
		/**
		 * 429 (6.35.0): this invitation's link has been mailed as many times as it may be
		 * ({@code POST /{id}/link-mails}). A link mailed again within a minute is {@code RESEND_TOO_SOON}.
		 */
		LINK_MAIL_LIMIT(429),
		/** A reason this consumer's contract does not know. Never sent by web-global. */
		UNKNOWN(503);

		/**
		 * {@link #TRUE_SUPER_SSO_UNCONFIGURED}'s name before 6.51.0: what this release writes for it, and what every
		 * release reads as it.
		 */
		public static final String LEGACY_TRUE_SUPER_SSO_UNCONFIGURED = "FLEET_SUPER_SSO_UNCONFIGURED";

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
		 * Whether a single sign-on ticket presented to {@code sso-acceptances} is spent on this refusal: on every one a
		 * retry with the same ticket could not change ({@code EMAIL_UNVERIFIED}, {@code EMAIL_TAKEN},
		 * {@code IDENTITY_LINKED}, {@code USERNAME_TAKEN}, {@code INVITE_INVALID}, {@code INVITE_USED},
		 * {@code INVITE_REVOKED}, {@code INVITE_EXPIRED}, {@code INVITE_LOCKED}, and from 6.30.0 {@code EMAIL_MISMATCH},
		 * {@code WRONG_TENANT} and {@code EMAIL_PROVEN}). Every other reason keeps it.
		 *
		 * @return true when the ticket is spent
		 */
		public boolean spendsTicket() {
			return switch (this) {
				case EMAIL_UNVERIFIED, EMAIL_TAKEN, IDENTITY_LINKED, USERNAME_TAKEN, INVITE_INVALID, INVITE_USED,
					INVITE_REVOKED, INVITE_EXPIRED, INVITE_LOCKED, EMAIL_MISMATCH, WRONG_TENANT, EMAIL_PROVEN -> true;
				default -> false;
			};
		}

		/**
		 * The name this reason is written with: {@value #LEGACY_TRUE_SUPER_SSO_UNCONFIGURED} for
		 * {@link #TRUE_SUPER_SSO_UNCONFIGURED}, which every gateway before 6.51.0 binds, and the constant's name for the
		 * others.
		 *
		 * @return the wire name
		 */
		@JsonValue
		public String wire() {
			return this == TRUE_SUPER_SSO_UNCONFIGURED ? LEGACY_TRUE_SUPER_SSO_UNCONFIGURED : name();
		}

		/**
		 * The reason a wire value names, by exact constant name, or {@value #LEGACY_TRUE_SUPER_SSO_UNCONFIGURED} for
		 * {@link #TRUE_SUPER_SSO_UNCONFIGURED}; anything else is {@link #UNKNOWN}.
		 *
		 * @param name the wire value
		 * @return the reason
		 */
		@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
		public static Reason fromWire(String name) {
			if (LEGACY_TRUE_SUPER_SSO_UNCONFIGURED.equals(name)) {
				return TRUE_SUPER_SSO_UNCONFIGURED;
			}
			for (Reason reason : values()) {
				if (reason.name().equals(name)) {
					return reason;
				}
			}
			return UNKNOWN;
		}
	}
}
