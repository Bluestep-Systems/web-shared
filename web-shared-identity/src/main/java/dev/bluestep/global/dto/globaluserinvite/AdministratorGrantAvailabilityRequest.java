package dev.bluestep.global.dto.globaluserinvite;

import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /console-global-user-invites/administrator-grant-availability} (6.23.0): which of these organizations'
 * tenant web can take the organization-administrator grant now, so the Console greys the switch out for the rest.
 *
 * @param tenantIds the organizations, by tenant id; at most {@value #MAX_TENANTS}
 */
public record AdministratorGrantAvailabilityRequest(
		@NotNull @Size(max = MAX_TENANTS) List<@NotNull String> tenantIds) {

	/** The most organizations one read asks about. */
	public static final int MAX_TENANTS = 200;

	/** Copies the ids. */
	public AdministratorGrantAvailabilityRequest {
		Objects.requireNonNull(tenantIds, "tenantIds");
		tenantIds = List.copyOf(tenantIds);
	}
}
