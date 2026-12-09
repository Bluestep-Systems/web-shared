package dev.bluestep.global.dto.globaluserinvite;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;

/**
 * What an invitation link offers, for the person who opened it (6.23.0): only what they need to decide. Never the
 * endorsements, the Console's label, an id or a key.
 *
 * @param kind                      what the account will be
 * @param resellerName              a RESELLER_SUPER invitation's reseller name, when web-global can name it
 * @param organizationNames         a USER invitation's vouching organizations, by name, in the invitation's order; a
 *                                  gone tenant is left out
 * @param administratorOrganizationNames those of them the account is also made an administrator in, by name, in the
 *                                  same order
 * @param invitedBy                 the inviting account's name
 * @param expiresAt                 when the link stops working; absent for one that never does (6.23.0 only)
 * @param emailHint                 6.30.0: the bound address, masked: {@code b***@example.com}
 * @param phoneHint                 6.30.0: the bound phone, masked: {@code (•••) •••-1234}; absent for a fleet super
 * @param needsPhone                6.30.0: whether the invitation needs a phone proof (not for a fleet super)
 * @param requiredSignIn            6.30.0: the single sign-on the email proof insists on, from the policy stamped at
 *                                  create; absent when any provider's verified address will do
 * @param mailedCodeOffered         6.30.0: whether the mailed-code email proof is offered (false while the mail relay
 *                                  is off, and always for a fleet super)
 * @param emailProven               6.30.0: whether the email is proven
 * @param phoneProven               6.30.0: whether the phone is proven
 * @param status                    6.30.0: where the invitation stands
 * @param signedInWith              6.37.0 (CU-1k5g91bubbb): the provider whose sign-in the invitation holds, waiting for
 *                                  the mailed code to prove the address ({@code microsoft}, {@code google}, else the
 *                                  issuer's host); absent when no sign-in is held
 *
 * <p>6.30.0 (CU-1k5g91btxjk) adds the members after {@code expiresAt}, each left off the wire when absent, so a 6.23.0
 * answer is the bytes it always was. Never the full address or number: whoever holds a stray link learns only
 * hints.</p>
 */
public record GlobalUserInvitation(
		GlobalUserKind kind,
		@Nullable String resellerName,
		List<String> organizationNames,
		List<String> administratorOrganizationNames,
		String invitedBy,
		@Nullable OffsetDateTime expiresAt,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String emailHint,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String phoneHint,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean needsPhone,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable InvitationRequiredSignIn requiredSignIn,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean mailedCodeOffered,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean emailProven,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean phoneProven,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable GlobalUserInviteStatus status,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String signedInWith) {

	/** Requires the always-present members and copies the names. */
	public GlobalUserInvitation {
		Objects.requireNonNull(kind, "kind");
		organizationNames = List.copyOf(organizationNames);
		administratorOrganizationNames = List.copyOf(administratorOrganizationNames);
		Objects.requireNonNull(invitedBy, "invitedBy");
	}

	/** The 6.30.0 view: no sign-in held. */
	public GlobalUserInvitation(GlobalUserKind kind, @Nullable String resellerName, List<String> organizationNames,
			List<String> administratorOrganizationNames, String invitedBy, @Nullable OffsetDateTime expiresAt,
			@Nullable String emailHint, @Nullable String phoneHint, @Nullable Boolean needsPhone,
			@Nullable InvitationRequiredSignIn requiredSignIn, @Nullable Boolean mailedCodeOffered,
			@Nullable Boolean emailProven, @Nullable Boolean phoneProven, @Nullable GlobalUserInviteStatus status) {
		this(kind, resellerName, organizationNames, administratorOrganizationNames, invitedBy, expiresAt, emailHint,
				phoneHint, needsPhone, requiredSignIn, mailedCodeOffered, emailProven, phoneProven, status, null);
	}

	/** The 6.23.0 view: none of 6.30.0's members. */
	public GlobalUserInvitation(GlobalUserKind kind, @Nullable String resellerName, List<String> organizationNames,
			List<String> administratorOrganizationNames, String invitedBy, @Nullable OffsetDateTime expiresAt) {
		this(kind, resellerName, organizationNames, administratorOrganizationNames, invitedBy, expiresAt, null, null,
				null, null, null, null, null, null, null);
	}

	/** {@link #signedInWith}, as an {@code Optional}. */
	public Optional<String> optSignedInWith() {
		return Optional.ofNullable(signedInWith);
	}

	/** {@link #emailHint}, as an {@code Optional}. */
	public Optional<String> optEmailHint() {
		return Optional.ofNullable(emailHint);
	}

	/** {@link #phoneHint}, as an {@code Optional}. */
	public Optional<String> optPhoneHint() {
		return Optional.ofNullable(phoneHint);
	}

	/** {@link #requiredSignIn}, as an {@code Optional}. */
	public Optional<InvitationRequiredSignIn> optRequiredSignIn() {
		return Optional.ofNullable(requiredSignIn);
	}

	/** {@link #needsPhone}, as an {@code Optional}. */
	public Optional<Boolean> optNeedsPhone() {
		return Optional.ofNullable(needsPhone);
	}

	/** {@link #mailedCodeOffered}, as an {@code Optional}. */
	public Optional<Boolean> optMailedCodeOffered() {
		return Optional.ofNullable(mailedCodeOffered);
	}

	/** {@link #emailProven}, as an {@code Optional}. */
	public Optional<Boolean> optEmailProven() {
		return Optional.ofNullable(emailProven);
	}

	/** {@link #phoneProven}, as an {@code Optional}. */
	public Optional<Boolean> optPhoneProven() {
		return Optional.ofNullable(phoneProven);
	}

	/** {@link #status}, as an {@code Optional}. */
	public Optional<GlobalUserInviteStatus> optStatus() {
		return Optional.ofNullable(status);
	}

	/** {@link #resellerName}, as an {@code Optional}. */
	public Optional<String> optResellerName() {
		return Optional.ofNullable(resellerName);
	}

	/** {@link #expiresAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}
}
