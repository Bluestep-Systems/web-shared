package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-promotion/{tenantId}/prepare} (1.2.0): the pre-flight of promoting one script. The tenant is the path's, never the body's.
 *
 * @param actingUser the global user the operation runs as (R-78)
 * @param script the script being promoted
 */
public record HarnessPrepareRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Valid HarnessObjectRef script) {

	/** Requires every component. */
	public HarnessPrepareRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(script, "script");
	}
}
