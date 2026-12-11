package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/update}: rename a general repository and/or move its default
 * branch, in that order, as web's {@code GitController.update} does (a rename that succeeds and a branch move that then
 * fails leaves the repository renamed, and the answer says so by carrying it as it ended up).
 *
 * <p>A rename is refused {@code GITSITE_REFERENCES} while a GitSite deploys from the repository, and
 * {@code NAME_TAKEN} when the new name is occupied or another repository's redirect; a default-branch move is never
 * refused for a GitSite, and is refused {@code BRANCH_MISSING} when no branch (a tag or commit does not do) has the
 * name. Neither change named, or both naming current values, is {@code UNCHANGED}.</p>
 *
 * @param actor         who it runs for
 * @param name          the repository's current name ({@link HarnessRepositoryRules#GENERAL_NAME_PATTERN})
 * @param newName       at most one element, the name to rename it to; empty to keep it
 * @param defaultBranch at most one element, the branch {@code HEAD} should name ({@link HarnessRepositoryRules#REF_PATTERN});
 *                      empty to keep it
 */
public record HarnessUpdateGeneralRepositoryRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String name,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String> newName,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.REF_PATTERN) String> defaultBranch) {

	/** Requires every component, and copies the lists so a request cannot change once built. */
	public HarnessUpdateGeneralRepositoryRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(name, "name");
		newName = List.copyOf(Objects.requireNonNull(newName, "newName"));
		defaultBranch = List.copyOf(Objects.requireNonNull(defaultBranch, "defaultBranch"));
	}
}
