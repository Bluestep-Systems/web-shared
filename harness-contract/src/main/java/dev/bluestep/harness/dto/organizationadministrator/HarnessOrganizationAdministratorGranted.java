package dev.bluestep.harness.dto.organizationadministrator;

import java.util.Objects;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * web's answer to {@code POST /harness/organization-administrators/{tenantId}} (1.1.0): the tenant asked about and
 * what came of the grant. {@code 200} for a valid id and body; {@code Cache-Control: no-store}. A key that is not a
 * global user's, or that web holds no global user for, is a {@code 422} with no body: nothing was written.
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param state  what web did; {@link HarnessAdministratorGrantState#UNKNOWN} only as a reader's binding of a newer one
 */
public record HarnessOrganizationAdministratorGranted(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessAdministratorGrantState state) {

	/** Requires both. */
	public HarnessOrganizationAdministratorGranted {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
	}
}
