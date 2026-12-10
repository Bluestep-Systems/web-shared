package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * The body of {@code POST /harness/package-check} (1.5.0): look at the tree of one commit of a marketplace package
 * repository, as it would be if pushed. Tenant-free and without an acting user: any web in the namespace can answer,
 * and nothing is written.
 *
 * @param repo      the package repository, by the marketplace's own name rule
 * @param commit    the commit to check, which web reads from the repository
 * @param extraTags the version tags the push would add, each with the commit it points at (not necessarily the one checked); empty when it adds none
 */
public record HarnessPackageCheckRequest(
		@NotNull @Valid HarnessPackageName repo,
		@NotNull @Valid HarnessCommitSha commit,
		@NotNull List<@Valid @NotNull HarnessPackageTagAt> extraTags) {

	/** Requires every component, and copies the list. */
	public HarnessPackageCheckRequest {
		Objects.requireNonNull(repo, "repo");
		Objects.requireNonNull(commit, "commit");
		extraTags = List.copyOf(extraTags);
	}

	/**
	 * Whether no tag is named twice: one tag cannot point at two commits.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether every tag name appears once
	 */
	@JsonIgnore
	@AssertTrue(message = "an extra tag is named at most once")
	public boolean isEveryTagOnce() {
		return extraTags.stream().map(HarnessPackageTagAt::tag).distinct().count() == extraTags.size();
	}
}
