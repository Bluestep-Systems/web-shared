package dev.bluestep.global.dto.myaccount;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * {@code GET /my-account/self-service} (6.33.0, CU-1k5g91btxz7): which of the self-service changes web-global takes now,
 * each its own switch (every one off unless an operator turns it on), so the Console offers only what will work.
 *
 * @param passwordChange   {@code PUT /my-account/credential} ({@code global.self-service.password-change.enabled}, and
 *                         one-way credentials accepted)
 * @param profile          {@code PUT /my-account/profile} ({@code global.self-service.profile.enabled})
 * @param emailChange      the two-step email change ({@code global.self-service.profile.enabled}, and the mail relay
 *                         and the code key in place)
 * @param passwordReset    the signed-out reset ({@code global.self-service.password-reset.enabled}, and the relay and
 *                         the code key in place)
 * @param hasPassword      whether the acting account holds a one-way password now: false for an account that signs in
 *                         only through single sign-on, or whose stored password is still the old reversible kind (it
 *                         resets instead)
 * @param passwordAllowed  whether the acting account may set or change a password at all: false for one with a linked
 *                         single sign-on identity (it signs in through that: ruling 40; unlinking it brings passwords
 *                         back), and for one whose kind requires single sign-on and holds no password yet (a fleet
 *                         super: ruling 39). The Console shows no Password card when false
 * @param ssoProvider      the provider of the account's linked identity when it has one ({@code microsoft}, else the
 *                         issuer's host: {@link dev.bluestep.global.dto.globaluserrecord.LinkedAccount#provider}),
 *                         for the line that says how this account signs in; absent when none is linked
 */
public record MySelfService(boolean passwordChange, boolean profile, boolean emailChange, boolean passwordReset,
		boolean hasPassword, boolean passwordAllowed,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String ssoProvider) {

	/** {@link #ssoProvider}, as an {@code Optional}. */
	public Optional<String> optSsoProvider() {
		return Optional.ofNullable(ssoProvider);
	}
}
