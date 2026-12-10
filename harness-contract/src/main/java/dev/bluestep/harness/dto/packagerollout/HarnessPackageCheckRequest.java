package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.dto.packagepromotion.HarnessRepoName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-check} (1.4.0): look at the tree of one commit of a marketplace package
 * repository, as it would be if pushed. Tenant-free and without an acting user: any web in the namespace can answer,
 * and nothing is written.
 *
 * @param repo      the package repository
 * @param commit    the commit to check, which web reads from the repository
 * @param extraTags the version tags the push would add, each pointing at the commit; empty when it adds none
 */
public record HarnessPackageCheckRequest(
		@NotNull @Valid HarnessRepoName repo,
		@NotNull @Valid HarnessCommitSha commit,
		@NotNull List<@Valid @NotNull HarnessPackageTag> extraTags) {

	/** Requires every component, and copies the list. */
	public HarnessPackageCheckRequest {
		Objects.requireNonNull(repo, "repo");
		Objects.requireNonNull(commit, "commit");
		extraTags = List.copyOf(extraTags);
	}
}
