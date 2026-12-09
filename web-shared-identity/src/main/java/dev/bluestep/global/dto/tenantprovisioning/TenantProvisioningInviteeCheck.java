package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * The answer to {@link TenantProvisioningInviteeCheckRequest} (6.38.0). Decided again when the tenant is ready.
 *
 * @param outcome what web-global would do
 * @param reason  why it would refuse ({@code INVITEE_INVITE_EXISTS}, {@code INVITEE_ACCOUNT_DISABLED}); absent unless
 *                {@code REFUSED}
 */
public record TenantProvisioningInviteeCheck(TenantProvisioningInviteeOutcome outcome,
		@Nullable TenantProvisioningReason reason) {

	/** An omitted outcome binds to null whatever the null-marking says; read as UNKNOWN. */
	public TenantProvisioningInviteeCheck {
		outcome = outcome == null ? TenantProvisioningInviteeOutcome.UNKNOWN : outcome;
	}

	/** {@link #reason}, as an {@code Optional}. */
	public Optional<TenantProvisioningReason> optReason() {
		return Optional.ofNullable(reason);
	}
}
