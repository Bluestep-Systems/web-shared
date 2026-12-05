package dev.bluestep.global.dto.globaluserinvite;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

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
 * @param expiresAt                 when the link stops working; absent for one that never does
 */
public record GlobalUserInvitation(
		GlobalUserKind kind,
		@Nullable String resellerName,
		List<String> organizationNames,
		List<String> administratorOrganizationNames,
		String invitedBy,
		@Nullable OffsetDateTime expiresAt) {

	/** Requires the always-present members and copies the names. */
	public GlobalUserInvitation {
		Objects.requireNonNull(kind, "kind");
		organizationNames = List.copyOf(organizationNames);
		administratorOrganizationNames = List.copyOf(administratorOrganizationNames);
		Objects.requireNonNull(invitedBy, "invitedBy");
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
