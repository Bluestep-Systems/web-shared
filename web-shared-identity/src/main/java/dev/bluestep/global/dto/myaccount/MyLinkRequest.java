package dev.bluestep.global.dto.myaccount;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /my-account/linked-accounts} (6.60.0, CU-1k5g91bvd89): the acting account adds a single sign-on identity
 * to itself, behind a step-up ticket ({@code B6P-Step-Up-Ticket}). Only the gateway sends it, once the provider's round
 * trip has proven the identity; the person never types any of it. The identity is appended to the account's linked
 * identities, so from then on the account signs in through a provider (ruling 40). Answered {@code 200}
 * {@link MySignInsChanged}.
 *
 * <p>Refused ({@link MyAccountWriteRefusal}) as {@link MyAccountWriteRefusal.Reason#IDENTITY_LINKED} when any account,
 * this one included, already carries the identity; {@link MyAccountWriteRefusal.Reason#ALREADY_LINKED} when the account
 * already holds an identity of that provider; {@link MyAccountWriteRefusal.Reason#INVALID_REQUEST} when the issuer is not
 * the named provider's; {@link MyAccountWriteRefusal.Reason#SIGN_IN_CHANGE_NOT_ALLOWED} for a kind whose sign-in is bound;
 * {@link MyAccountWriteRefusal.Reason#LINKED_ACCOUNTS_UNREADABLE} when the account's stored identities cannot all be read;
 * {@link MyAccountWriteRefusal.Reason#STEP_UP_STALE} when the step-up ticket's factor is older than the change allows.
 * The sizes here are only how much is read at all, as {@code LinkedAccount} holds them.
 * {@link #toString()} prints only the provider.</p>
 *
 * @param provider the provider's id as the gateway names it ({@code microsoft}, {@code google}); the issuer must be one
 *                 of its own
 * @param issuer   the ID token's {@code iss}, exactly as the token carries it
 * @param subject  the ID token's {@code sub}, exactly
 */
public record MyLinkRequest(@NotBlank @Size(max = MAX_PROVIDER) String provider,
		@NotBlank @Size(max = MAX_IDENTITY) String issuer, @NotBlank @Size(max = MAX_IDENTITY) String subject) {

	/** The longest provider id read at all. */
	public static final int MAX_PROVIDER = 100;

	/** The longest issuer or subject, as {@link dev.bluestep.global.dto.globaluserrecord.LinkedAccount} holds them. */
	public static final int MAX_IDENTITY = 1000;

	/** Requires every member. */
	public MyLinkRequest {
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(issuer, "issuer");
		Objects.requireNonNull(subject, "subject");
	}

	/** Never the issuer or the subject. */
	@Override
	public String toString() {
		return "MyLinkRequest[provider=" + provider + ", issuer=<redacted>, subject=<redacted>]";
	}
}
