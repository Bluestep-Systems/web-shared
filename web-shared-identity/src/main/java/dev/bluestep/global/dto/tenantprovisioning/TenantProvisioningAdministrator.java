package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * The new tenant's first administrator, and what became of them (6.38.0). {@link #toString()} never prints the
 * address.
 *
 * @param name     the name the creator gave
 * @param email    the address the creator gave
 * @param outcome  what web-global did
 * @param inviteId the invitation's id ({@code INVITED}, {@code INVITED_LINK_NOT_MAILED}); absent otherwise
 * @param user     the account granted ({@code GRANTED}); absent otherwise
 */
public record TenantProvisioningAdministrator(String name, String email, TenantProvisioningAdministratorOutcome outcome,
		@Nullable String inviteId, @Nullable GlobalUserKey user) {

	/** Requires the name and address; an omitted outcome is UNKNOWN. */
	public TenantProvisioningAdministrator {
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(email, "email");
		outcome = outcome == null ? TenantProvisioningAdministratorOutcome.UNKNOWN : outcome;
	}

	/** {@link #inviteId}, as an {@code Optional}. */
	public Optional<String> optInviteId() {
		return Optional.ofNullable(inviteId);
	}

	/** {@link #user}, as an {@code Optional}. */
	public Optional<GlobalUserKey> optUser() {
		return Optional.ofNullable(user);
	}

	/** Everything but the address. */
	@Override
	public String toString() {
		return "TenantProvisioningAdministrator[name=" + name + ", email=<redacted>, outcome=" + outcome + ", inviteId="
				+ inviteId + ", user=" + user + "]";
	}
}
