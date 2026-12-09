package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.globaluserinvite.GlobalUserInviteCreateRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The person who will administer the new tenant (6.38.0). When the tenant is ready, web-global invites a new address
 * (a GI0 invitation bound to it, the creator as inviter) or grants an enabled account that has it. Never a password.
 * {@link #toString()} prints the name only.
 *
 * @param name  the person's name, at most {@value #MAX_NAME} characters
 * @param email their address
 * @param phone their mobile, {@code +1XXXXXXXXXX}, only when the invitation options require a phone for a USER
 *              invitation (today they do not); absent otherwise
 */
public record TenantProvisioningAdministratorInput(
		@NotBlank @Size(max = MAX_NAME) String name,
		@NotBlank @Size(max = GlobalUserInviteCreateRequest.MAX_EMAIL) String email,
		@Nullable @Size(max = MAX_PHONE) String phone) {

	/** The longest name. */
	public static final int MAX_NAME = 200;

	/** The longest phone. */
	public static final int MAX_PHONE = 20;

	/** Requires the name and address. */
	public TenantProvisioningAdministratorInput {
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(email, "email");
	}

	/** {@link #phone}, as an {@code Optional}. */
	public Optional<String> optPhone() {
		return Optional.ofNullable(phone);
	}

	/** The name; the address and phone redacted. */
	@Override
	public String toString() {
		return "TenantProvisioningAdministratorInput[name=" + name + ", email=<redacted>, phone=<redacted>]";
	}
}
