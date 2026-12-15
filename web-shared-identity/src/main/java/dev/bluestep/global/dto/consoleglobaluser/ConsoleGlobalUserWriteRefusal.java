package dev.bluestep.global.dto.consoleglobaluser;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Why web-global refused one of the Console's global-user writes (from 6.18.0): the body of the 403, 409 or 412 that
 * {@code PUT /console-global-users/{classid}/{seqnum}/disabled} and
 * {@code DELETE /console-global-users/{classid}/{seqnum}/access-tokens/{id}} answer, and from 6.20.0 also the 403,
 * 409, 412, 422 or 503 of {@code PUT /console-global-users/{classid}/{seqnum}/endorsements}, and from 6.22.0 the 403,
 * 409, 412 or 503 of {@code POST /console-global-users/{classid}/{seqnum}/linked-accounts/{id}/unlink} (and
 * {@link Reason#CONSOLE_ACCESS_REQUIRED} on every Console write), and from 6.33.0 the refusals of
 * {@code POST /console-global-users/{classid}/{seqnum}/password-reset}, and from 6.46.0 the refusals of
 * {@code PUT /console-global-users/{classid}/{seqnum}/profile} and {@code PUT .../kind}, and from 6.52.0 the
 * endorsement write's custom-token refusals. Nothing was written. A plain 404 (no body) is an account no global user
 * carries.
 *
 * <p>Forward binding, as {@code MyAccountRefusal}'s: a reason a newer app adds binds as {@link Reason#UNKNOWN}, which
 * the gateway answers as web-global being unavailable, never as a refusal it understood.</p>
 *
 * @param reason  what stands in the way
 * @param message a sentence for the person, naming no key and no secret
 */
public record ConsoleGlobalUserWriteRefusal(Reason reason, String message) {

	/** An omitted reason or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public ConsoleGlobalUserWriteRefusal {
		reason = reason == null ? Reason.UNKNOWN : reason;
		message = message == null ? "" : message;
	}

	/** One thing that stands in the way, and the status web-global answers it with. */
	public enum Reason {
		/** 403: the acting account is not an enabled true-super (a super with no reseller), read fresh. */
		NOT_PERMITTED,
		/**
		 * 403: the acting account named itself; a second true-super must enable or disable it. From 6.46.0 also its own
		 * profile or kind: its own profile is changed from My Account, its kind by another true-super.
		 */
		SELF_MODIFICATION,
		/**
		 * 409: turning this account off would leave no enabled true-super; or (6.20.0) removing its ENDORSE, or turning
		 * off an enabled true-super who holds it, would leave no enabled true-super holding ENDORSE. From 6.46.0 also a
		 * kind change that would leave either.
		 */
		LAST_HOLDER,
		/**
		 * 403: no step-up ticket, or one web-global no longer honours (unknown, expired, another account's, used up, or
		 * issued before the acting account's password changed).
		 */
		STEP_UP_REQUIRED,
		/** 412: the account has changed since the Console read it (its version or its credential counter moved). */
		VERSION_MISMATCH,
		/**
		 * 403: web-global's Console writes are switched off ({@code global.console-writes.enabled}; for the endorsement
		 * write, {@code global.endorsements.write.enabled}).
		 */
		WRITES_DISABLED,
		/**
		 * 403 (6.20.0): the acting account's own endorsements, read fresh, do not include ENDORSE. Changing another
		 * account's endorsements needs it, as in the monolith. From web-global's 6.42.0 release, under every
		 * tag, also a password reset sent to another true-super (CU-1k5g91buy2y); from 6.46.0 another true-super's
		 * profile change, and any kind change into or out of true-super. From 6.52.0 also an endorsement write that adds
		 * a custom token ({@link ConsoleGlobalUserEndorsementsRequest#addUnrecognized}): only ENDORSE allows that, never a
		 * grant right.
		 */
		ENDORSE_REQUIRED,
		/** 422 (6.20.0): an id the change asks the account to hold is not a catalog endorsement. */
		UNKNOWN_ENDORSEMENT,
		/**
		 * 422 (6.20.0): a token the change asks to keep is not one of the account's unrecognized tokens now. A token is
		 * added through {@link ConsoleGlobalUserEndorsementsRequest#addUnrecognized} (6.52.0), never through the keep
		 * list.
		 */
		KEEP_NOT_STORED,
		/**
		 * 422 (6.20.0): the endorsements would be longer than 2991 UTF-8 bytes, which no longer fits the column once
		 * enciphered.
		 */
		TOO_LONG,
		/**
		 * 503 (6.20.0): web-global cannot read or write endorsements safely now: it holds no key, the account's or the
		 * acting account's stored endorsements do not decrypt to text, or the new value did not read back as written.
		 * Also a disable of an enabled true-super with stored endorsements when no other enabled true-super's
		 * endorsements read as holding ENDORSE: without that proof of a remaining holder (and of the key), it might be
		 * the last holder, whatever its own value reads as. Nothing was written. From web-global's 6.42.0 release also a
		 * password reset to another true-super, when the acting account's endorsements cannot be read; from 6.46.0 the
		 * same for a profile or kind change that needs ENDORSE, or a kind change out of true-super when no other enabled
		 * true-super's endorsements read as holding ENDORSE.
		 */
		ENDORSEMENTS_UNAVAILABLE,
		/**
		 * 403 (6.22.0, CU-1k5g91br5v7): the acting true-super's own endorsements, read fresh, do not hold
		 * {@code CONSOLE_ACCESS}, the temporary Console gate, while web-global requires it
		 * ({@code global.console-access.required}). Any Console write.
		 *
		 * <p>Rollout: a gateway before 6.22.0 does not know this reason and binds it as {@link #UNKNOWN}, which it
		 * answers as web-global being unavailable, so every Console write fails as an outage. Keep
		 * {@code global.console-access.required} off until every gateway is on 6.22.0 (and web-global is seeded).</p>
		 */
		CONSOLE_ACCESS_REQUIRED,
		/**
		 * 409 (6.22.0): the account carries no linked identity with that id (gone since it was read, or never there). Not
		 * a 404: a 404 with a body is the contract's not-served answer, and a plain 404 is no such account.
		 */
		LINKED_ACCOUNT_NOT_FOUND,
		/**
		 * 409 (6.22.0): the unlink would leave the account no way to sign in: no other linked identity and no stored
		 * password of either kind.
		 */
		LAST_SIGN_IN_METHOD,
		/**
		 * 503 (6.22.0): the account's stored linked identities cannot all be read, so an unlink could erase ones nobody
		 * was shown. Nothing was written.
		 */
		LINKED_ACCOUNTS_UNREADABLE,
		/**
		 * 409 (6.24.0, CU-1k5g91btqvr): the account holds no access token with that id, on the token's
		 * {@code refreshable} write. Not a 404, for {@link #LINKED_ACCOUNT_NOT_FOUND}'s reason.
		 */
		TOKEN_NOT_FOUND,
		/**
		 * 409 (6.30.0, CU-1k5g91btxjk): turning on an account an invitation made and is waiting to have confirmed. It is
		 * turned on by confirming the invitation, never by the enable route. From 6.46.0 also a kind change to such an
		 * account: the invitation's kind is the one it is confirmed with; and a profile correction of one: the invitation
		 * holds the address it proved.
		 */
		AWAITING_INVITE_CONFIRMATION,
		/**
		 * 409 (6.33.0, CU-1k5g91btxz7): a password reset cannot be sent to this account: it is turned off, has no
		 * confirmed address, or signs in only through single sign-on. From 6.42.0 an unconfirmed address is not refused
		 * when the acting super confirms it ({@link ConsoleGlobalUserPasswordResetRequest#confirmsEmail}), unless the
		 * account has no username to complete the reset with. An account with no address is always refused: a caller tells
		 * the two apart by {@link ConsoleGlobalUser#email} and {@link ConsoleGlobalUser#emailValidated}.
		 */
		RESET_NOT_OFFERED,
		/**
		 * 429 (6.33.0): this account's reset codes for now are used up (one a minute, five an hour); the answer carries
		 * {@code Retry-After}.
		 */
		RESET_LIMIT,
		/**
		 * 503 (6.33.0): the reset is switched off ({@code global.self-service.password-reset.enabled}), or the mail relay
		 * or the code key is not in place, or the relay did not take the code. Nothing is pending.
		 */
		RESET_UNAVAILABLE,
		/** 422 (6.46.0, CU-1k5g91buy2y): a first or last name blank once trimmed, or too long. */
		INVALID_NAME,
		/** 422 (6.46.0): a username outside {@link ConsoleGlobalUserProfileRequest#USERNAME_PATTERN}. */
		INVALID_USERNAME,
		/**
		 * 422 (6.46.0): an address that is not one plain address, or none for an account that holds one: an address is
		 * never removed from the Console.
		 */
		INVALID_EMAIL,
		/** 409 (6.46.0): another account holds that username, case ignored. */
		USERNAME_TAKEN,
		/** 409 (6.46.0): another account, or a live invitation, holds that address, case ignored. */
		EMAIL_TAKEN,
		/**
		 * 422 (6.46.0): the account's kind, as it is or as the change would make it, binds its address to a domain (a
		 * true-super's, while one is configured) and the address is outside it. The message names the domain.
		 */
		EMAIL_DOMAIN_REQUIRED,
		/**
		 * 422 (6.46.0): a kind change that names a reseller for a kind other than a reseller super, or none for one.
		 */
		RESELLER_INVALID,
		/** 422 (6.46.0): the reseller a kind change names is not one web-global knows. */
		RESELLER_NOT_FOUND,
		/**
		 * 409 (6.46.0): making an account a true-super needs a sign-in that meets a true-super invitation's: a linked
		 * Microsoft sign-in from BlueStep's own tenant. The account has none, or no tenant is configured.
		 *
		 * <p>Named {@value #LEGACY_TRUE_SUPER_SIGN_IN_REQUIRED} before 6.51.0 (the true-super rename): written by that
		 * name still ({@link #wire()}), since a gateway before 6.51.0 binds only it, and read by either.</p>
		 */
		TRUE_SUPER_SIGN_IN_REQUIRED,
		/**
		 * 422 (6.52.0, CU-1k5g91bvrw4): a custom token the endorsement write asks to add is empty, longer than
		 * {@link ConsoleGlobalUserEndorsementsRequest#MAX_TOKEN_LENGTH} characters, or holds whitespace, a control
		 * character or an unpaired surrogate ({@link ConsoleGlobalUserEndorsementsRequest#customTokenRefusal}). Only a
		 * request that adds sends it, and only a 6.52.0 sender adds.
		 */
		INVALID_CUSTOM_ENDORSEMENT,
		/**
		 * 422 (6.52.0): a custom token the endorsement write asks to add is exactly a catalog id; it is granted through
		 * {@link ConsoleGlobalUserEndorsementsRequest#endorsements} instead.
		 */
		CUSTOM_ENDORSEMENT_IS_CATALOG,
		/**
		 * 409 (6.52.0): a custom token the endorsement write asks to add is one the account already holds, and an
		 * explicit {@link ConsoleGlobalUserEndorsementsRequest#keepUnrecognized} list leaves it out: kept and dropped at
		 * once. Nothing changed (ruling 2026-12-15).
		 */
		CONTRADICTORY_ENDORSEMENTS,
		/** A reason this consumer's contract does not know. Never sent by the app. */
		UNKNOWN;

		/**
		 * {@link #TRUE_SUPER_SIGN_IN_REQUIRED}'s name before 6.51.0: what this release writes for it, and what every
		 * release reads as it.
		 */
		public static final String LEGACY_TRUE_SUPER_SIGN_IN_REQUIRED = "FLEET_SUPER_SIGN_IN_REQUIRED";

		/**
		 * The name this reason is written with: {@value #LEGACY_TRUE_SUPER_SIGN_IN_REQUIRED} for
		 * {@link #TRUE_SUPER_SIGN_IN_REQUIRED}, which every gateway before 6.51.0 binds, and the constant's name for the
		 * others.
		 *
		 * @return the wire name
		 */
		@JsonValue
		public String wire() {
			return this == TRUE_SUPER_SIGN_IN_REQUIRED ? LEGACY_TRUE_SUPER_SIGN_IN_REQUIRED : name();
		}

		/**
		 * The reason a wire value names, by exact constant name, or {@value #LEGACY_TRUE_SUPER_SIGN_IN_REQUIRED} for
		 * {@link #TRUE_SUPER_SIGN_IN_REQUIRED}; anything else is {@link #UNKNOWN}.
		 */
		@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
		public static Reason fromWire(String name) {
			if (LEGACY_TRUE_SUPER_SIGN_IN_REQUIRED.equals(name)) {
				return TRUE_SUPER_SIGN_IN_REQUIRED;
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
