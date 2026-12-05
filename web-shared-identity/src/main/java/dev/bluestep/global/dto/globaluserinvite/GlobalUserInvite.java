package dev.bluestep.global.dto.globaluserinvite;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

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
		@Nullable ConsoleActor revokedBy) {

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
