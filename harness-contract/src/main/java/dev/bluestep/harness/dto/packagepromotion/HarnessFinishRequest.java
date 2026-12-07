package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-promotion/{tenantId}/finish} (1.2.0): after the gateway adopted the repository, apply the Package, convert the script from GIT to MARKETPLACE and clear the promotion state, in one tenant transaction (R-14, R-88). Idempotent.
 *
 * @param actingUser the global user the operation runs as (R-78)
 * @param script the script being promoted
 * @param repoName the repository's name in the marketplace
 * @param commit the commit that was committed, now the repository's tagged head
 */
public record HarnessFinishRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Valid HarnessObjectRef script,
		@NotNull @Valid HarnessRepoName repoName,
		@NotNull @Valid HarnessCommitSha commit) {

	/** Requires every component. */
	public HarnessFinishRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(script, "script");
		Objects.requireNonNull(repoName, "repoName");
		Objects.requireNonNull(commit, "commit");
	}
}
