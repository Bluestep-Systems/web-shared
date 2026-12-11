package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * One file of a tree: its path at the ref, and the object id a file or blob request names it by.
 *
 * @param path the file's path ({@link HarnessRepositoryRules#PATH_PATTERN})
 * @param sha  its blob's object id, 40 lowercase hex digits
 */
public record HarnessRepositoryTreeEntry(
		@NotNull @Pattern(regexp = HarnessRepositoryRules.PATH_PATTERN) String path,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SHA_PATTERN) String sha) {

	/** Requires both. */
	public HarnessRepositoryTreeEntry {
		Objects.requireNonNull(path, "path");
		Objects.requireNonNull(sha, "sha");
	}
}
