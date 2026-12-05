package dev.bluestep.global.dto.globaluserinvite;

import java.util.Optional;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonCreator;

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
 */
public record GlobalUserInviteRefusal(Reason reason, String message, @Nullable String id, @Nullable String field,
		@Nullable Long max) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public GlobalUserInviteRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** A refusal naming nothing further. */
	public GlobalUserInviteRefusal(Reason reason, String message) {
		this(reason, message, null, null, null);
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
		/** 403: the acting account is not an enabled fleet super, read fresh. */
		NOT_PERMITTED(403),
		/** 403: the acting fleet super's own endorsements lack CONSOLE_ACCESS while web-global requires it. */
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
		 * 409: the invitation was withdrawn, or its inviter no longer stands behind it (no longer an enabled fleet super,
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
		 * Whether a single sign-on ticket presented to {@code sso-acceptances} is spent on this refusal: on every one a
		 * retry with the same ticket could not change ({@code EMAIL_UNVERIFIED}, {@code EMAIL_TAKEN},
		 * {@code IDENTITY_LINKED}, {@code USERNAME_TAKEN}, every {@code INVITE_*}). Every other reason keeps it.
		 *
		 * @return true when the ticket is spent
		 */
		public boolean spendsTicket() {
			return switch (this) {
				case EMAIL_UNVERIFIED, EMAIL_TAKEN, IDENTITY_LINKED, USERNAME_TAKEN, INVITE_INVALID, INVITE_USED,
					INVITE_REVOKED, INVITE_EXPIRED, INVITE_LOCKED -> true;
				default -> false;
			};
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
