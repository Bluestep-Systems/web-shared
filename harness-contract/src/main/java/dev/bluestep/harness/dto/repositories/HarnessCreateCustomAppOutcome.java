package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST .../create-custom-app} (1.9.0). {@code 200} for a valid id and a body that binds and
 * validates, whatever came of the write; {@code 400} otherwise; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: {@code CHANGED} carries the new general repository and the new site, and no refusal;
 * {@code REFUSED} carries one refusal and nothing else; {@code TENANT_ABSENT} carries nothing. web never answers
 * {@code UNCHANGED} (the create is not idempotent: an existing repository is {@code NAME_TAKEN}) nor {@code NOT_FOUND}
 * (it names nothing that could be missing), so neither validates.</p>
 *
 * <p>{@code REFUSED} means nothing was written, except {@code FORGE_UNAVAILABLE}: the outcome is unknown, and the
 * caller re-reads the repository list. web records a {@code CHANGED} create with its actor; the gateway audits it under
 * {@code REPOSITORIES}.</p>
 *
 * @param tenant     the tenant asked about, {@code U<number>}
 * @param state      what came of the write; UNKNOWN only as a reader's binding of a newer one
 * @param repository one element with {@code CHANGED}, the general repository made, seeded with its one commit
 * @param site       one element with {@code CHANGED}, the GitSite made, deploying from it; its host empty when the
 *                   request named none
 * @param refusal    one element with {@code REFUSED}, why
 */
public record HarnessCreateCustomAppOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryWriteState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepository> repository,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessGitSiteRef> site,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepositoryRefusal> refusal) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessCreateCustomAppOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		repository = List.copyOf(Objects.requireNonNull(repository, "repository"));
		site = List.copyOf(Objects.requireNonNull(site, "site"));
		refusal = List.copyOf(Objects.requireNonNull(refusal, "refusal"));
	}

	/**
	 * A refused create.
	 *
	 * @param tenant  the tenant asked about
	 * @param refusal why
	 * @return the answer
	 */
	public static HarnessCreateCustomAppOutcome refused(String tenant, HarnessRepositoryRefusal refusal) {
		return new HarnessCreateCustomAppOutcome(tenant, HarnessRepositoryWriteState.REFUSED, List.of(), List.of(),
			List.of(refusal));
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the outcome's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case CHANGED -> repository.size() == 1 && site.size() == 1 && refusal.isEmpty()
				&& repository.getFirst().kind() == HarnessRepositoryKind.GENERAL;
			case REFUSED -> refusal.size() == 1 && repository.isEmpty() && site.isEmpty();
			case TENANT_ABSENT -> repository.isEmpty() && site.isEmpty() && refusal.isEmpty();
			case UNCHANGED, NOT_FOUND -> false;
			case UNKNOWN -> true;
		};
	}
}
