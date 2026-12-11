package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/tree}: every file of a repository at a ref. A read, so no
 * acting user. The tenant is the path's, never the body's.
 *
 * @param id  the repository, as a list answer named it; of a kind this contract knows
 * @param ref at most one element, a branch, tag or full commit sha ({@link HarnessRepositoryRules#REF_PATTERN}); empty
 *            for the default branch
 */
public record HarnessRepositoryTreeRequest(
		@NotNull @Valid HarnessRepositoryId id,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.REF_PATTERN) String> ref) {

	/** Requires every component, and copies the list so a request cannot change once built. */
	public HarnessRepositoryTreeRequest {
		Objects.requireNonNull(id, "id");
		ref = List.copyOf(Objects.requireNonNull(ref, "ref"));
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
