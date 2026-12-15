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
 * The body of {@code POST /harness/repositories/{tenantId}/deploy-gitsite}: deploy a general repository as a GitSite
 * (Console's "Deploy as a Custom App"), pointing an existing site of the path's tenant at {@code forge:<name>}, or
 * making a new one, at {@code ref} with {@code indexPath} as its index.
 *
 * <p>Exactly one of {@code siteId} and {@code siteName}. A site id web resolves only in the path's tenant: one of
 * another tenant, or no GitSite, is {@code NOT_FOUND}. An empty repository is refused {@code REPOSITORY_EMPTY}; a ref
 * naming no branch, tag or commit of it is refused {@code INVALID_REQUEST} on {@code ref}. A site with no domain takes
 * a deploy like any other.</p>
 *
 * <p><b>Who the site is made as.</b> A new site is made as the tenant's own primary administrator (its root unit's),
 * never as the actor: the actor is never added to the site's administrators, nor made a member of the tenant, and is
 * recorded only in web's audit line. A tenant whose root unit has no primary administrator is refused
 * {@code NO_TENANT_ADMINISTRATOR} for a new site, before anything is written (1.9.0; an earlier web answered it with a
 * {@code 503}). Repointing an existing site makes no site and needs no administrator.</p>
 *
 * <p>Served under 1.7.0, 1.8.0 and 1.9.0 alike: a deploy needs no web on 1.9.0. Only the stricter {@code ref} rule
 * ({@link HarnessRepositoryRules#BRANCH_PATTERN}, 1.9.0) and the refusal code are new; the rule newly refuses no ref git
 * can hold.</p>
 *
 * <p>web takes {@code indexPath} exactly as sent: it never URL-decodes, case-folds or normalises it (no {@code %2e},
 * no {@code \} as a separator), so what passes {@link HarnessRepositoryRules#PATH_PATTERN} is what the site serves.</p>
 *
 * @param actor     who it runs for
 * @param name      the general repository's name ({@link HarnessRepositoryRules#GENERAL_NAME_PATTERN})
 * @param siteId    at most one element, an existing GitSite of the tenant to repoint
 *                  ({@link HarnessRepositoryRules#SITE_ID_PATTERN})
 * @param siteName  at most one element, the name of a new GitSite to make
 *                  ({@link HarnessRepositoryRules#SITE_NAME_PATTERN})
 * @param ref       the branch, tag or commit to deploy ({@link HarnessRepositoryRules#BRANCH_PATTERN}: git's rule, a
 *                  full sha passing)
 * @param indexPath the site's index file in the repository ({@link HarnessRepositoryRules#PATH_PATTERN})
 */
public record HarnessDeployGitSiteRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String name,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_ID_PATTERN) String> siteId,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_NAME_PATTERN) String> siteName,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.BRANCH_PATTERN) String ref,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.PATH_PATTERN) String indexPath) {

	/** Requires every component, and copies the lists so a request cannot change once built. */
	public HarnessDeployGitSiteRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(name, "name");
		siteId = List.copyOf(Objects.requireNonNull(siteId, "siteId"));
		siteName = List.copyOf(Objects.requireNonNull(siteName, "siteName"));
		Objects.requireNonNull(ref, "ref");
		Objects.requireNonNull(indexPath, "indexPath");
	}

	/**
	 * Exactly one site: an existing one or a new one.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether exactly one of {@code siteId} and {@code siteName} is set
	 */
	@JsonIgnore
	@AssertTrue(message = "exactly one of siteId and siteName")
	public boolean isOneSite() {
		return siteId.size() + siteName.size() == 1;
	}
}
