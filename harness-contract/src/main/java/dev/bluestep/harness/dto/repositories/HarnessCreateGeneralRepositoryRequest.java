package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/create}: create a general repository in the path tenant's
 * general org. Idempotent: a repository already living at the name is {@code UNCHANGED}. A name that is only another
 * repository's former name (a rename redirect) is refused {@code NAME_TAKEN}, never created over.
 *
 * @param actor who it runs for
 * @param name  the new repository's name ({@link HarnessRepositoryRules#GENERAL_NAME_PATTERN})
 */
public record HarnessCreateGeneralRepositoryRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String name) {

	/** Requires every component. */
	public HarnessCreateGeneralRepositoryRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(name, "name");
	}
}
