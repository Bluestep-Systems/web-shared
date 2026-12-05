package dev.bluestep.global.dto.globaluserinvite;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.consoleglobaluser.ConsoleActor;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleReseller;
import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * One invitation as the Console lists it (6.23.0): what the account will be, and where the link stands. Never the
 * link's secret or its hash, and never a single sign-on ticket.
 *
 * @param id                        the invitation's id, a UUID
 * @param kind                      what the account will be
 * @param reseller                  a RESELLER_SUPER invitation's reseller, with the name web-global holds for it (absent
 *                                  when it cannot name it); absent for any other kind
 * @param organizationIds           a USER invitation's vouching organizations, by tenant id ({@code U<number>}), in the
 *                                  order given, without repeats; empty for any other kind
 * @param administratorOrganizationIds the subset of {@link #organizationIds} the account is also made an
 *                                  administrator in, in the same order; empty for any other kind
 * @param endorsements              the catalog endorsement ids the account holds from the start, in catalog order
 * @param label                     who the inviter said it is for; the Console's only, never the invitee's; may be empty
 * @param status                    where it stands now
 * @param createdAt                 when it was made
 * @param createdBy                 the fleet super who made it
 * @param expiresAt                 when its link stops working; absent for a link that never expires (USER only)
 * @param acceptedAt                when its link made the account; absent until then
 * @param acceptedUser              the account it made; absent until then
 * @param revokedAt                 when it was withdrawn; absent unless it was
 * @param revokedBy                 who withdrew it; absent unless it was withdrawn
 * @param email                     6.30.0: the address the invitation is bound to
 * @param phone                     6.30.0: the phone it is bound to, {@code +1XXXXXXXXXX}; absent for a fleet super
 * @param emailProvenAt             6.30.0: when the invitee proved the address; absent until then
 * @param emailProvenVia            6.30.0: how; absent until then
 * @param phoneProvenAt             6.30.0: when the invitee proved the phone; absent until then (always, for a fleet
 *                                  super)
 * @param confirmedAt               6.30.0: when its account was turned on; absent until then
 * @param confirmedBy               6.30.0: who turned it on; absent until then
 * @param allowedActions            6.30.0: what the acting account may do with it now, by the invite policy
 * @param linkReplacedAt            6.30.0: when its link was last replaced by an address correction; absent if never
 *
 * <p>6.30.0 (CU-1k5g91btxjk) adds the members after {@code revokedBy}, each left off the wire when absent, so a 6.23.0
 * answer is the bytes it always was. For a bound invitation {@code acceptedAt} and {@code acceptedUser} mean "both
 * proofs done, the switched-off account made", and {@code expiresAt} is always present. {@link #toString()} never prints
 * the address or the number.</p>
 */
public record GlobalUserInvite(
		String id,
		GlobalUserKind kind,
		@Nullable ConsoleReseller reseller,
		List<String> organizationIds,
		List<String> administratorOrganizationIds,
		List<String> endorsements,
		String label,
		GlobalUserInviteStatus status,
		OffsetDateTime createdAt,
		ConsoleActor createdBy,
		@Nullable OffsetDateTime expiresAt,
		@Nullable OffsetDateTime acceptedAt,
		@Nullable GlobalUserKey acceptedUser,
		@Nullable OffsetDateTime revokedAt,
		@Nullable ConsoleActor revokedBy,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String email,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String phone,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable OffsetDateTime emailProvenAt,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable InvitationEmailProof emailProvenVia,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable OffsetDateTime phoneProvenAt,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable OffsetDateTime confirmedAt,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable ConsoleActor confirmedBy,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable GlobalUserInviteActions allowedActions,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable OffsetDateTime linkReplacedAt) {

	/** Requires the always-present members and copies the lists. */
	public GlobalUserInvite {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(kind, "kind");
		organizationIds = List.copyOf(organizationIds);
		administratorOrganizationIds = List.copyOf(administratorOrganizationIds);
		endorsements = List.copyOf(endorsements);
		Objects.requireNonNull(label, "label");
		Objects.requireNonNull(status, "status");
		Objects.requireNonNull(createdAt, "createdAt");
		Objects.requireNonNull(createdBy, "createdBy");
	}

	/** The 6.23.0 invitation: none of 6.30.0's members. */
	public GlobalUserInvite(String id, GlobalUserKind kind, @Nullable ConsoleReseller reseller,
			List<String> organizationIds, List<String> administratorOrganizationIds, List<String> endorsements,
			String label, GlobalUserInviteStatus status, OffsetDateTime createdAt, ConsoleActor createdBy,
			@Nullable OffsetDateTime expiresAt, @Nullable OffsetDateTime acceptedAt, @Nullable GlobalUserKey acceptedUser,
			@Nullable OffsetDateTime revokedAt, @Nullable ConsoleActor revokedBy) {
		this(id, kind, reseller, organizationIds, administratorOrganizationIds, endorsements, label, status, createdAt,
				createdBy, expiresAt, acceptedAt, acceptedUser, revokedAt, revokedBy, null, null, null, null, null, null,
				null, null, null);
	}

	/** {@link #email}, as an {@code Optional}. */
	public Optional<String> optEmail() {
		return Optional.ofNullable(email);
	}

	/** {@link #phone}, as an {@code Optional}. */
	public Optional<String> optPhone() {
		return Optional.ofNullable(phone);
	}

	/** {@link #emailProvenAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optEmailProvenAt() {
		return Optional.ofNullable(emailProvenAt);
	}

	/** {@link #emailProvenVia}, as an {@code Optional}. */
	public Optional<InvitationEmailProof> optEmailProvenVia() {
		return Optional.ofNullable(emailProvenVia);
	}

	/** {@link #phoneProvenAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optPhoneProvenAt() {
		return Optional.ofNullable(phoneProvenAt);
	}

	/** {@link #confirmedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optConfirmedAt() {
		return Optional.ofNullable(confirmedAt);
	}

	/** {@link #confirmedBy}, as an {@code Optional}. */
	public Optional<ConsoleActor> optConfirmedBy() {
		return Optional.ofNullable(confirmedBy);
	}

	/** {@link #allowedActions}, as an {@code Optional}. */
	public Optional<GlobalUserInviteActions> optAllowedActions() {
		return Optional.ofNullable(allowedActions);
	}

	/** {@link #linkReplacedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optLinkReplacedAt() {
		return Optional.ofNullable(linkReplacedAt);
	}

	/** Never the address or the number. */
	@Override
	public String toString() {
		return "GlobalUserInvite[id=" + id + ", kind=" + kind + ", reseller=" + reseller + ", organizationIds="
				+ organizationIds + ", administratorOrganizationIds=" + administratorOrganizationIds + ", endorsements="
				+ endorsements + ", label=" + label + ", status=" + status + ", createdAt=" + createdAt + ", createdBy="
				+ createdBy + ", expiresAt=" + expiresAt + ", acceptedAt=" + acceptedAt + ", acceptedUser=" + acceptedUser
				+ ", revokedAt=" + revokedAt + ", revokedBy=" + revokedBy + ", email="
				+ (email == null ? "<none>" : "<redacted>") + ", phone=" + (phone == null ? "<none>" : "<redacted>")
				+ ", emailProvenAt=" + emailProvenAt + ", emailProvenVia=" + emailProvenVia + ", phoneProvenAt="
				+ phoneProvenAt + ", confirmedAt=" + confirmedAt + ", confirmedBy=" + confirmedBy + ", allowedActions="
				+ allowedActions + ", linkReplacedAt=" + linkReplacedAt + "]";
	}

	/** {@link #reseller}, as an {@code Optional}. */
	public Optional<ConsoleReseller> optReseller() {
		return Optional.ofNullable(reseller);
	}

	/** {@link #expiresAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/** {@link #acceptedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optAcceptedAt() {
		return Optional.ofNullable(acceptedAt);
	}

	/** {@link #acceptedUser}, as an {@code Optional}. */
	public Optional<GlobalUserKey> optAcceptedUser() {
		return Optional.ofNullable(acceptedUser);
	}

	/** {@link #revokedAt}, as an {@code Optional}. */
	public Optional<OffsetDateTime> optRevokedAt() {
		return Optional.ofNullable(revokedAt);
	}

	/** {@link #revokedBy}, as an {@code Optional}. */
	public Optional<ConsoleActor> optRevokedBy() {
		return Optional.ofNullable(revokedBy);
	}
}
