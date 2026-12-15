package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/create-custom-app} (1.9.0): create a general repository in
 * the path tenant's general org and a new GitSite deploying from it, together (Console's "New Custom App"). Only a web
 * that offers 1.9.0 in its handshake serves it; web-global asks the handshake first, and Console answers
 * {@code UNAVAILABLE not-available} for a tenant whose web is older. {@code deploy-gitsite} needs no 1.9.0.
 *
 * <p><b>Not idempotent.</b> A repository already living at {@code repositoryName}, a former name of another that still
 * redirects to it, or a name a GitSite already deploys from ({@code forge:<name>}) while the repository is gone, is
 * refused {@code NAME_TAKEN}: never taken over, never {@code UNCHANGED}. A retry after {@code FORGE_UNAVAILABLE}
 * re-reads the repository list first.</p>
 *
 * <p><b>Checked first.</b> web checks everything before writing anything, in this order: the host's shape is valid and
 * not one of web's reserved names ({@code INVALID_REQUEST} on {@code domainPrefix}); the tenant's root unit has a
 * primary administrator ({@code NO_TENANT_ADMINISTRATOR}); the repository name is free ({@code NAME_TAKEN}); no site of
 * the tenant has the site name, case ignored ({@code SITE_NAME_TAKEN}); no site of any tenant this web serves answers
 * on the host ({@code DOMAIN_TAKEN}: web routes a host to its tenant across the namespace, so a host shared between
 * tenants would hand one tenant's traffic to another). Each of those means nothing was written. A repository someone else makes at the name between
 * the check and the write is {@code NAME_TAKEN} too, and nothing is written.</p>
 *
 * <p><b>The writes.</b> web makes the repository private, on {@code branch} as its default; seeds it with one commit on
 * {@code branch}, a minimal starter page at {@code indexPath}; then makes the site deploying from
 * {@code forge:<repositoryName>} at {@code branch} with {@code indexPath} as its index, bound to {@code host} when one
 * is given. The seed commit is authored by the BlueStep service identity, never the actor, so no actor's name or
 * address enters a history everyone holding GIT_GENERAL can clone. The starter page names neither the app nor the
 * repository. If a write fails after the repository was made, web deletes the repository only if this call made it,
 * and answers {@code FORGE_UNAVAILABLE}: the outcome is unknown, and the caller re-reads.</p>
 *
 * <p><b>Who the site is made as.</b> The tenant's own primary administrator (its root unit's), never the actor: the
 * actor is never added to the site's administrators, nor made a member of the tenant, and is recorded only in web's
 * audit line. So nothing the actor gains outlasts their access to the tenant.</p>
 *
 * <p><b>The domain.</b> {@code host} is a full host, never a prefix. web-global owns the reseller's default domain: it
 * composes {@code <domainPrefix>.<default domain>}, and refuses a prefix itself when the reseller has none. web never
 * reads the global reseller; it checks only the host's shape, its reserved names, and that no site of any tenant it
 * serves answers on it.
 * Without a host the site has no domain, and reaches people only through the site list until one is bound.</p>
 *
 * <p><b>Refusal fields.</b> An {@code INVALID_REQUEST} names the field as Console's {@code CreateCustomAppInput} spells
 * it: {@code siteName} as {@code name}, {@code host} as {@code domainPrefix}, and {@code repositoryName},
 * {@code indexPath} and {@code branch} as themselves. The two conflicts with a field in Console travel as their own
 * codes: {@code SITE_NAME_TAKEN} ({@code name}) and {@code DOMAIN_TAKEN} ({@code domainPrefix}); {@code NAME_TAKEN} is
 * {@code repositoryName}.</p>
 *
 * <p>web takes {@code indexPath} exactly as sent, as {@code deploy-gitsite} does: never URL-decoded, case-folded or
 * normalised.</p>
 *
 * @param actor          who it runs for, recorded in the audit only
 * @param siteName       the new GitSite's name ({@link HarnessRepositoryRules#SITE_NAME_PATTERN}), unique among the
 *                       tenant's sites, case ignored
 * @param repositoryName the new general repository's name ({@link HarnessRepositoryRules#GENERAL_NAME_PATTERN})
 * @param indexPath      the starter page's path, and the site's index ({@link HarnessRepositoryRules#PATH_PATTERN})
 * @param branch         the repository's first and default branch, which the site serves
 *                       ({@link HarnessRepositoryRules#NEW_BRANCH_PATTERN}: never {@code HEAD}, a 40-hex name or
 *                       {@code refs/...})
 * @param host           at most one element, the host to bind the site to ({@link HarnessRepositoryRules#SITE_HOST_PATTERN});
 *                       empty for a site with no domain
 */
public record HarnessCreateCustomAppRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_NAME_PATTERN) String siteName,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String repositoryName,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.PATH_PATTERN) String indexPath,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.NEW_BRANCH_PATTERN) String branch,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_HOST_PATTERN) String> host) {

	/** Requires every component, and copies the list so a request cannot change once built. */
	public HarnessCreateCustomAppRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(siteName, "siteName");
		Objects.requireNonNull(repositoryName, "repositoryName");
		Objects.requireNonNull(indexPath, "indexPath");
		Objects.requireNonNull(branch, "branch");
		host = List.copyOf(Objects.requireNonNull(host, "host"));
	}
}
