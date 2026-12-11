package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/delete}: destroy a general repository and all its history.
 * Idempotent: a name nothing lives at is {@code UNCHANGED}. Refused {@code GITSITE_REFERENCES} while a GitSite deploys
 * from it, and {@code NAME_TAKEN} when the name only redirects to another repository (which a delete would destroy in
 * its place).
 *
 * @param actor who it runs for
 * @param name  the repository's name ({@link HarnessRepositoryRules#GENERAL_NAME_PATTERN})
 */
public record HarnessDeleteGeneralRepositoryRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String name) {

	/** Requires every component. */
	public HarnessDeleteGeneralRepositoryRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(name, "name");
	}
}
