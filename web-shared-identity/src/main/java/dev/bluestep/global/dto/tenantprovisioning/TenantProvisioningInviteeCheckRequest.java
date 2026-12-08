package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;

import dev.bluestep.global.dto.globaluserinvite.GlobalUserInviteCreateRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /tenant-provisioning/invitee-checks} (6.38.0): what web-global would do for this first administrator's
 * address. A POST so the address never sits in a URL or an access log. Answers {@link TenantProvisioningInviteeCheck}.
 *
 * @param email the address
 */
public record TenantProvisioningInviteeCheckRequest(
		@NotBlank @Size(max = GlobalUserInviteCreateRequest.MAX_EMAIL) String email) {

	/** Requires the address. */
	public TenantProvisioningInviteeCheckRequest {
		Objects.requireNonNull(email, "email");
	}

	/** The address never in a log line. */
	@Override
	public String toString() {
		return "TenantProvisioningInviteeCheckRequest[email=<redacted>]";
	}
}
