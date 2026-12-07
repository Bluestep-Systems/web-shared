package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-promotion/{tenantId}/test} (1.2.0): test the package in the origin org against the reviewed package.yaml before anything moves (R-44). Writes nothing.
 *
 * @param actingUser the global user the operation runs as (R-78)
 * @param script the script being promoted
 * @param packageYaml the reviewed package.yaml text, as the promoter left it
 */
public record HarnessTestRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Valid HarnessObjectRef script,
		@NotNull String packageYaml) {

	/** Requires every component. */
	public HarnessTestRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(script, "script");
		Objects.requireNonNull(packageYaml, "packageYaml");
	}
}
