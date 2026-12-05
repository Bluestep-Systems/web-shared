package dev.bluestep.global.dto.globaluserinvite;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;
import dev.bluestep.global.dto.tenantaccess.ResellerKey;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * The Console's {@code POST /console-global-user-invites} (6.23.0): what the account an invitation makes will be. The
 * acting fleet super rides in {@code B6P-Acting-Global-User} and their step-up ticket in {@code B6P-Step-Up-Ticket},
 * never in the body.
 *
 * <p>Bean validation bounds only the sizes a parser should not have to hold; every rule the Console words is
 * web-global's, answered as a {@link GlobalUserInviteRefusal} with its reason (a reseller where it does not belong,
 * an expiry out of bounds, an id not in the catalog).</p>
 *
 * @param kind                      what the account will be
 * @param reseller                  RESELLER_SUPER's reseller; required for it and refused for any other kind
 * @param organizationIds           USER only: the vouching organizations by tenant id, at most
 *                                  {@value #MAX_ORGANIZATIONS} distinct, repeats tolerated
 * @param administratorOrganizationIds USER only: those of {@link #organizationIds} the account is also made an
 *                                  administrator in; a subset of them, at most
 *                                  {@value #MAX_ADMINISTRATOR_ORGANIZATIONS} distinct, repeats tolerated
 * @param endorsements              catalog endorsement ids the account holds from the start; repeats tolerated
 * @param expiresInSeconds          how long the link lives, {@value #MIN_EXPIRY_SECONDS} seconds up; from 6.30.0
 *                                  required for every kind, a USER's at most {@value #MAX_USER_EXPIRY_SECONDS} and a
 *                                  super's at most {@value #MAX_SUPER_EXPIRY_SECONDS} (6.23.0 allowed a USER's to be
 *                                  absent, never expiring, or up to {@value #MAX_EXPIRY_SECONDS})
 * @param label                     who it is for, at most {@value #MAX_LABEL} characters; absent is empty
 * @param email                     6.30.0: the invitee's address, which the invitation is bound to; required (a
 *                                  request without one is {@code INVALID_REQUEST}, field {@code email}, which is how a
 *                                  6.23.0 caller's request is refused); a fleet super's must end in the invite
 *                                  policy's domain
 * @param phone                     6.30.0: the invitee's US or Canada mobile number in any common format, stored as
 *                                  {@code +1XXXXXXXXXX}; required for RESELLER_SUPER and USER, refused for FLEET_SUPER
 *
 * <p>6.30.0 (CU-1k5g91btxjk) adds {@code email} and {@code phone}, both omitted from the wire when absent; the 6.23.0
 * constructor stays. {@link #toString()} never prints the address or the number.</p>
 */
public record GlobalUserInviteCreateRequest(
		@NotNull GlobalUserKind kind,
		@Nullable ResellerKey reseller,
		@NotNull @Size(max = MAX_LISTED) List<@NotNull String> organizationIds,
		@NotNull @Size(max = MAX_LISTED) List<@NotNull String> administratorOrganizationIds,
		@NotNull @Size(max = MAX_LISTED) List<@NotNull String> endorsements,
		@Nullable Long expiresInSeconds,
		@Nullable @Size(max = MAX_LISTED) String label,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable @Size(max = MAX_EMAIL) String email,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable @Size(max = MAX_PHONE) String phone) {

	/** The shortest a link may live: five minutes. */
	public static final long MIN_EXPIRY_SECONDS = 300L;

	/** The longest a 6.23.0 link could live: 365 days. From 6.30.0 a USER's lives at most {@link #MAX_USER_EXPIRY_SECONDS}. */
	public static final long MAX_EXPIRY_SECONDS = 365L * 24 * 60 * 60;

	/** 6.30.0: the longest a global user's (USER) link may live: 30 days. */
	public static final long MAX_USER_EXPIRY_SECONDS = 30L * 24 * 60 * 60;

	/** 6.30.0: the longest address, in characters. */
	public static final int MAX_EMAIL = 254;

	/** 6.30.0: the longest phone number web-global reads at all, in characters, before it normalises it. */
	public static final int MAX_PHONE = 40;

	/** The longest a fleet or reseller super's link may live: 7 days. */
	public static final long MAX_SUPER_EXPIRY_SECONDS = 7L * 24 * 60 * 60;

	/** The most distinct vouching organizations one invitation names. */
	public static final int MAX_ORGANIZATIONS = 100;

	/**
	 * The most distinct organizations one invitation makes the account an administrator in: each is a grant in that
	 * tenant's web, and all of them must finish within the acceptance's budget.
	 */
	public static final int MAX_ADMINISTRATOR_ORGANIZATIONS = 25;

	/** The longest label, in characters. */
	public static final int MAX_LABEL = 100;

	/** The most entries a list (or characters a label) may carry before web-global reads it at all. */
	public static final int MAX_LISTED = 1000;

	/** Reads an omitted list as empty (an omitted member binds to null whatever the null-marking says). */
	public GlobalUserInviteCreateRequest {
		Objects.requireNonNull(kind, "kind");
		organizationIds = organizationIds == null ? List.of() : List.copyOf(organizationIds);
		administratorOrganizationIds = administratorOrganizationIds == null ? List.of()
				: List.copyOf(administratorOrganizationIds);
		endorsements = endorsements == null ? List.of() : List.copyOf(endorsements);
	}

	/** The 6.23.0 request: no address, no phone. */
	public GlobalUserInviteCreateRequest(GlobalUserKind kind, @Nullable ResellerKey reseller, List<String> organizationIds,
			List<String> administratorOrganizationIds, List<String> endorsements, @Nullable Long expiresInSeconds,
			@Nullable String label) {
		this(kind, reseller, organizationIds, administratorOrganizationIds, endorsements, expiresInSeconds, label, null,
				null);
	}

	/** {@link #email}, as an {@code Optional}. */
	public Optional<String> optEmail() {
		return Optional.ofNullable(email);
	}

	/** {@link #phone}, as an {@code Optional}. */
	public Optional<String> optPhone() {
		return Optional.ofNullable(phone);
	}

	/** Never the address or the number. */
	@Override
	public String toString() {
		return "GlobalUserInviteCreateRequest[kind=" + kind + ", reseller=" + reseller + ", organizationIds="
				+ organizationIds + ", administratorOrganizationIds=" + administratorOrganizationIds + ", endorsements="
				+ endorsements + ", expiresInSeconds=" + expiresInSeconds + ", label=" + label + ", email="
				+ (email == null ? "<none>" : "<redacted>") + ", phone=" + (phone == null ? "<none>" : "<redacted>") + "]";
	}

	/** {@link #reseller}, as an {@code Optional}. */
	public Optional<ResellerKey> optReseller() {
		return Optional.ofNullable(reseller);
	}

	/** {@link #expiresInSeconds}, as an {@code Optional}. */
	public OptionalLong optExpiresInSeconds() {
		return expiresInSeconds == null ? OptionalLong.empty() : OptionalLong.of(expiresInSeconds);
	}

	/** {@link #label}, as an {@code Optional}. */
	public Optional<String> optLabel() {
		return Optional.ofNullable(label);
	}
}
