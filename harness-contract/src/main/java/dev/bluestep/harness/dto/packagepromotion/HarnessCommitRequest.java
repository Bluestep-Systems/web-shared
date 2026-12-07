package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-promotion/{tenantId}/commit} (1.2.0): freeze the script (R-80) and commit the reviewed package.yaml to the origin repo's master (R-79). Idempotent for the same package.yaml.
 *
 * @param actingUser the global user the operation runs as (R-78)
 * @param script the script being promoted
 * @param packageYaml the reviewed package.yaml text, as the promoter left it
 * @param expectedMasterHead the master head the promoter reviewed against, as prepare saw it; a moved head is refused
 */
public record HarnessCommitRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Valid HarnessObjectRef script,
		@NotNull String packageYaml,
		@NotNull @Valid HarnessCommitSha expectedMasterHead) {

	/** Requires every component. */
	public HarnessCommitRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(script, "script");
		Objects.requireNonNull(packageYaml, "packageYaml");
		Objects.requireNonNull(expectedMasterHead, "expectedMasterHead");
	}
}
