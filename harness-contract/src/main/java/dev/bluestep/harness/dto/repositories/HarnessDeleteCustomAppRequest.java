package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/delete-custom-app} (1.10.0): delete a Custom App, that is a
 * GitSite of the path tenant, every domain filed under it, and the general repository it deploys from (Console's
 * "Delete Custom App"). Only a web that offers 1.10.0 in its handshake serves it; web-global asks the handshake first,
 * and Console answers {@code PRECONDITION not-available} for a tenant whose web is older.
 *
 * <p><b>Not idempotent.</b> A second call finds no site: {@code SITE_NOT_FOUND}, never {@code UNCHANGED}.</p>
 *
 * <p><b>Checked first.</b> web checks everything before deleting anything, in this order: the site id is well formed
 * ({@code INVALID_REQUEST} on {@code siteId}); the tenant has a site of that id that is a GitSite
 * ({@code SITE_NOT_FOUND}: an unknown id, and a site of any other kind, answer the same); no other site of the tenant
 * deploys from the same repository ({@code GITSITE_REFERENCES}, which names a site that would be stranded); the tenant's root unit has a primary
 * administrator, whom web runs the delete as (never the actor; {@code NO_TENANT_ADMINISTRATOR}). Each of those means
 * nothing was deleted, and all of them are checked before any write.</p>
 *
 * <p><b>The effects, in order, as one operation.</b> (1) The site and every domain filed under it are deleted in one
 * transaction, through the DAO that routes the domains to web-global when the domain gateway switch is on, so the hosts
 * are free at once. (2) Then the forge repository the site deployed from ({@code forge:<name>}) is deleted. If that
 * fails, the call still succeeds: the outcome is {@code CHANGED} with {@code repositoryDeleted} false, because the site
 * is gone, which is what the caller asked for; the site is never brought back, and the repository stays in the list for
 * the caller to delete there. A site that deploys from anything but a general repository has no repository to delete.
 * {@code FORGE_UNAVAILABLE} is therefore answered only when the forge could not be asked before anything was deleted,
 * and then nothing was.</p>
 *
 * <p><b>Audit.</b> web records a {@code CHANGED} delete with its actor, naming the tenant, the site, the hosts and the repository;
 * the gateway audits it under {@code REPOSITORIES}.</p>
 *
 * <p><b>Refusal fields.</b> An {@code INVALID_REQUEST} names {@code siteId}, as Console's {@code deleteCustomApp}
 * argument spells it.</p>
 *
 * @param actor  who it runs for, recorded in the audit only
 * @param siteId the site to delete, {@code <classId>___<seqNum>} ({@link HarnessRepositoryRules#SITE_ID_PATTERN})
 */
public record HarnessDeleteCustomAppRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_ID_PATTERN) String siteId) {

	/** Requires every component. */
	public HarnessDeleteCustomAppRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(siteId, "siteId");
	}
}
