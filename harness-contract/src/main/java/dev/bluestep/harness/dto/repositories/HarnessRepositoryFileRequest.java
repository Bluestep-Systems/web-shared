package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/file} (the file as text) and of
 * {@code POST /harness/repositories/{tenantId}/blob} (its raw bytes, streamed). A read, so no acting user. The tenant
 * is the path's, never the body's.
 *
 * <p>web reads the blob by {@code sha} from the repository {@code id} names, and from no other; {@code path} names it
 * (the tree's path for it, which the gateway's download takes its file name from) and is held to the path rule, but
 * web does not look the file up by it.</p>
 *
 * @param id   the repository, as a list answer named it; of a kind this contract knows
 * @param sha  the blob's object id, as a tree answer gave it: 40 lowercase hex digits
 * @param path the file's path, as the tree gave it ({@link HarnessRepositoryRules#PATH_PATTERN})
 */
public record HarnessRepositoryFileRequest(
		@NotNull @Valid HarnessRepositoryId id,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SHA_PATTERN) String sha,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.PATH_PATTERN) String path) {

	/** Requires every component. */
	public HarnessRepositoryFileRequest {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(sha, "sha");
		Objects.requireNonNull(path, "path");
	}

	/**
	 * The id names a kind this contract knows.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it does
	 */
	@JsonIgnore
	@AssertTrue(message = "the id names a kind this contract knows")
	public boolean isIdKindKnown() {
		return id.isKnownKind();
	}
}
