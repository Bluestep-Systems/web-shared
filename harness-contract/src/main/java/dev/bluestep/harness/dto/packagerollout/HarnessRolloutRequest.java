package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.dto.packagepromotion.HarnessRepoName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-rollout/{tenantId}/test} and of {@code .../apply} (1.4.0): move one package
 * to a pushed commit in the tenant's manifest sets that run it. The tenant is the path's, never the body's. The test
 * writes nothing; the apply writes each set as the acting user's account, so tenant rights and the schema history's
 * author line belong to the person who pushed.
 *
 * <p>The package is held at the commit only for the operation: other sets' recorded pins on it do not hold the move
 * back, and every set that runs it moves together, one after another. The test of one set stands on the commit
 * and tags given, not on the repository's refs, which have not moved yet.</p>
 *
 * @param actingUser the global user the operation runs as
 * @param pkg        the package repository
 * @param commit     the pending commit the package moves to
 * @param extraTags  the version tags the push adds, each pointing at the commit, which a range requirement may take;
 *                   empty when it adds none
 * @param sets       the sets to move; empty means every set of the tenant that runs the package
 */
public record HarnessRolloutRequest(
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Valid HarnessRepoName pkg,
		@NotNull @Valid HarnessCommitSha commit,
		@NotNull List<@Valid @NotNull HarnessPackageTag> extraTags,
		@NotNull List<@Valid @NotNull HarnessSetName> sets) {

	/** Requires every component, and copies the lists. */
	public HarnessRolloutRequest {
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(pkg, "pkg");
		Objects.requireNonNull(commit, "commit");
		extraTags = List.copyOf(extraTags);
		sets = List.copyOf(sets);
	}
}
