package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * One file of a tree: its path at the ref, and the object id a file or blob request names it by.
 *
 * @param path the file's path as git holds it ({@link HarnessRepositoryRules#DISPLAY_PATH_PATTERN}): it may hold
 *             characters a request may not name, and then the file lists but cannot be opened
 * @param sha  its blob's object id, 40 lowercase hex digits
 */
public record HarnessRepositoryTreeEntry(
		@NotNull @Pattern(regexp = HarnessRepositoryRules.DISPLAY_PATH_PATTERN) String path,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SHA_PATTERN) String sha) {

	/** Requires both. */
	public HarnessRepositoryTreeEntry {
		Objects.requireNonNull(path, "path");
		Objects.requireNonNull(sha, "sha");
	}
}
