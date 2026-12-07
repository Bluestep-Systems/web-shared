package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-promotion/{tenantId}/assign-alt-ids} (1.2.0): write the altIds that prepare found missing. Idempotent.
 *
 * @param actingUser the global user the operation runs as (R-78)
 * @param script the script being promoted
 */
public record HarnessAssignAltIdsRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Valid HarnessObjectRef script) {

	/** Requires every component. */
	public HarnessAssignAltIdsRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(script, "script");
	}
}
