package dev.bluestep.global.dto.myaccount;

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
 */
public record MySelfService(boolean passwordChange, boolean profile, boolean emailChange, boolean passwordReset,
		boolean hasPassword) {
}
