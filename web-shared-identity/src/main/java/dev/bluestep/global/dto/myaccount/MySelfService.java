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
 * @param emailConfirmation from 6.37.0 (CU-1k5g91bubbb): whether the account can confirm its own current address by a
 *                         mailed code ({@code POST /my-account/email-confirmation}: the mail relay and the code key in
 *                         place), My Account's "Confirm email address"; absent from an older web-global, which
 *                         serves no such route ({@link #confirmsEmail()} reads that as false)
 * @param signInMethods    from 6.60.0 (CU-1k5g91bvd89): whether the account may change its own sign-ins now (add a
 *                         provider, remove one while another stays, or switch to a password instead:
 *                         {@link MyLinkRequest}, {@link MySignInRemovalRequest}, {@link MyPasswordInsteadRequest};
 *                         {@code global.self-service.sign-in-methods.enabled}, one-way credentials accepted and the
 *                         mail relay in place, a kind whose sign-in is not bound, and the identities readable); absent
 *                         from an older web-global, which serves no such route ({@link #changesSignIns()} reads that as
 *                         false)
 * @param tenantRequests   from 6.64.0 (CU-1k5g91byd14): whether a person may ask for a tenant now
 *                         ({@code global.self-service.tenant-requests.enabled}); absent from an older web-global, which
 *                         serves no such route ({@link #asksForTenants()} reads that as false)
 */
public record MySelfService(boolean passwordChange, boolean profile, boolean emailChange, boolean passwordReset,
		boolean hasPassword, boolean passwordAllowed,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String ssoProvider,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean emailConfirmation,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean signInMethods,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean tenantRequests) {

	/** 6.33.0's shape: no word on email confirmation. */
	public MySelfService(boolean passwordChange, boolean profile, boolean emailChange, boolean passwordReset,
			boolean hasPassword, boolean passwordAllowed, @Nullable String ssoProvider) {
		this(passwordChange, profile, emailChange, passwordReset, hasPassword, passwordAllowed, ssoProvider, null);
	}

	/** 6.37.0's shape: no word on changing sign-ins. */
	public MySelfService(boolean passwordChange, boolean profile, boolean emailChange, boolean passwordReset,
			boolean hasPassword, boolean passwordAllowed, @Nullable String ssoProvider,
			@Nullable Boolean emailConfirmation) {
		this(passwordChange, profile, emailChange, passwordReset, hasPassword, passwordAllowed, ssoProvider,
				emailConfirmation, null);
	}

	/** 6.60.0's shape: no word on asking for a tenant. */
	public MySelfService(boolean passwordChange, boolean profile, boolean emailChange, boolean passwordReset,
			boolean hasPassword, boolean passwordAllowed, @Nullable String ssoProvider,
			@Nullable Boolean emailConfirmation, @Nullable Boolean signInMethods) {
		this(passwordChange, profile, emailChange, passwordReset, hasPassword, passwordAllowed, ssoProvider,
				emailConfirmation, signInMethods, null);
	}

	/** {@link #emailConfirmation}, as an {@code Optional}: empty from a web-global older than 6.37.0. */
	public Optional<Boolean> optEmailConfirmation() {
		return Optional.ofNullable(emailConfirmation);
	}

	/** Whether the account can confirm its own address now: {@link #emailConfirmation}, absent read as false. */
	public boolean confirmsEmail() {
		return Boolean.TRUE.equals(emailConfirmation);
	}

	/** {@link #signInMethods}, as an {@code Optional}: empty from a web-global older than 6.60.0. */
	public Optional<Boolean> optSignInMethods() {
		return Optional.ofNullable(signInMethods);
	}

	/** Whether the account may change its own sign-ins now: {@link #signInMethods}, absent read as false. */
	public boolean changesSignIns() {
		return Boolean.TRUE.equals(signInMethods);
	}

	/** {@link #tenantRequests}, as an {@code Optional}: empty from a web-global older than 6.64.0. */
	public Optional<Boolean> optTenantRequests() {
		return Optional.ofNullable(tenantRequests);
	}

	/** Whether a person may ask for a tenant now: {@link #tenantRequests}, absent read as false. */
	public boolean asksForTenants() {
		return Boolean.TRUE.equals(tenantRequests);
	}

	/** {@link #ssoProvider}, as an {@code Optional}. */
	public Optional<String> optSsoProvider() {
		return Optional.ofNullable(ssoProvider);
	}
}
