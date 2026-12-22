package dev.bluestep.harness.testing;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * The harness's wire, as JSON both sides' tests read: web's controller test asserts that it answers these, and
 * web-global's harness client test has a stub server answer them. One file per sample, beside this class.
 */
public enum HarnessWireSamples {

	/** U9000000000001 found, two rows in name order. */
	TENANT_KNOWLEDGE_BASE_ROWS_FOUND("tenant-knowledge-base-rows-found.json"),

	/** U9000000000001 found, no rows (the schema has no knowledge_base table yet, or no knowledge bases). */
	TENANT_KNOWLEDGE_BASE_ROWS_FOUND_EMPTY("tenant-knowledge-base-rows-found-empty.json"),

	/** U9000000000002 absent from this namespace. */
	TENANT_KNOWLEDGE_BASE_ROWS_ABSENT("tenant-knowledge-base-rows-absent.json"),

	/** What a newer web might answer: a state and a field 1.0.0 does not know. Binds as UNKNOWN. */
	TENANT_KNOWLEDGE_BASE_ROWS_NEWER_STATE("tenant-knowledge-base-rows-newer-state.json"),

	/** 1.1.0: the grant's body, global user (222222, 4242). */
	ORGANIZATION_ADMINISTRATOR_GRANT("organization-administrator-grant.json"),

	/** 1.1.0: U9000000000001's organization gained the administrator. */
	ORGANIZATION_ADMINISTRATOR_GRANTED("organization-administrator-granted.json"),

	/** 1.1.0: U9000000000001's organization already had the administrator; nothing written. */
	ORGANIZATION_ADMINISTRATOR_ALREADY("organization-administrator-already.json"),

	/** 1.1.0: U9000000000002 absent from this namespace; nothing written. */
	ORGANIZATION_ADMINISTRATOR_TENANT_ABSENT("organization-administrator-tenant-absent.json"),

	/** 1.2.0: prepare's body, global user (222222, 4242), script (530021, 46479). */
	PACKAGE_PROMOTION_PREPARE_REQUEST("package-promotion-prepare-request.json"),

	/** 1.2.0: prepare found one object lacking an altId; proposals set. */
	PACKAGE_PROMOTION_PREPARE_READY("package-promotion-prepare-ready.json"),

	/** 1.2.0: prepare refused an unpublished script. */
	PACKAGE_PROMOTION_PREPARE_REFUSED("package-promotion-prepare-refused.json"),

	/** 1.2.0: assignAltIds' body. */
	PACKAGE_PROMOTION_ASSIGN_ALT_IDS_REQUEST("package-promotion-assign-alt-ids-request.json"),

	/** 1.2.0: one altId assigned. */
	PACKAGE_PROMOTION_ASSIGN_ALT_IDS_OUTCOME("package-promotion-assign-alt-ids-outcome.json"),

	/** 1.2.0: test's body, with the reviewed package.yaml. */
	PACKAGE_PROMOTION_TEST_REQUEST("package-promotion-test-request.json"),

	/** 1.2.0: the test passed. */
	PACKAGE_PROMOTION_TEST_PASSED("package-promotion-test-passed.json"),

	/** 1.2.0: the test failed with a refusal. */
	PACKAGE_PROMOTION_TEST_FAILED("package-promotion-test-failed.json"),

	/** 1.2.0: commit's body, with the expected master head. */
	PACKAGE_PROMOTION_COMMIT_REQUEST("package-promotion-commit-request.json"),

	/** 1.2.0: committed; the new commit sha. */
	PACKAGE_PROMOTION_COMMIT_COMMITTED("package-promotion-commit-committed.json"),

	/** 1.2.0: commit refused, master moved. */
	PACKAGE_PROMOTION_COMMIT_REFUSED("package-promotion-commit-refused.json"),

	/** 1.2.0: finish's body, with the marketplace repository name and the commit. */
	PACKAGE_PROMOTION_FINISH_REQUEST("package-promotion-finish-request.json"),

	/** 1.2.0: finished. */
	PACKAGE_PROMOTION_FINISH_FINISHED("package-promotion-finish-finished.json"),

	/** 1.2.0: status COMMITTED and frozen. */
	PACKAGE_PROMOTION_STATUS_COMMITTED("package-promotion-status-committed.json"),

	/** 1.2.0: status NOT_STARTED. */
	PACKAGE_PROMOTION_STATUS_NOT_STARTED("package-promotion-status-not-started.json"),

	/** 1.2.0: prepare found objects (the script among them) with no altId; nothing proposed. */
	PACKAGE_PROMOTION_PREPARE_ALT_IDS_MISSING("package-promotion-prepare-alt-ids-missing.json"),

	/** 1.2.0: every object already had an altId. */
	PACKAGE_PROMOTION_ASSIGN_ALT_IDS_NOTHING_MISSING("package-promotion-assign-alt-ids-nothing-missing.json"),

	/** 1.2.0: status ADOPTED. */
	PACKAGE_PROMOTION_STATUS_ADOPTED("package-promotion-status-adopted.json"),

	/** 1.2.0: the tenant's schema is not in this namespace. */
	PACKAGE_PROMOTION_STATUS_TENANT_ABSENT("package-promotion-status-tenant-absent.json"),

	/** 1.2.0: the tenant has no script of that reference. */
	PACKAGE_PROMOTION_STATUS_SCRIPT_ABSENT("package-promotion-status-script-absent.json"),

	/** 1.3.0: b6p-07's facts: suffix bluestep.net, template available, PostgreSQL 17. */
	TENANT_PROVISIONING_NAMESPACE("tenant-provisioning-namespace.json"),

	/** 1.3.0: U9000000000001's profile and three units, one nested. */
	TENANT_PROVISIONING_SOURCE_FOUND("tenant-provisioning-source-found.json"),

	/** 1.3.0: U9000000000002 lives in another namespace. */
	TENANT_PROVISIONING_SOURCE_NOT_HERE("tenant-provisioning-source-not-here.json"),

	/** 1.3.0: administrator for the template: web's rule only. */
	TENANT_PROVISIONING_USERNAME_AVAILABLE("tenant-provisioning-username-available.json"),

	/** 1.3.0: administrator is taken in U9000000000001. */
	TENANT_PROVISIONING_USERNAME_TAKEN("tenant-provisioning-username-taken.json"),

	/** 1.3.0: a username that breaks web's rule. */
	TENANT_PROVISIONING_USERNAME_INVALID("tenant-provisioning-username-invalid.json"),

	/** 1.3.0: a cross-namespace copy of U9000000000001: clear, with two warnings and large files listed. */
	TENANT_PROVISIONING_PREFLIGHT_CLEAR("tenant-provisioning-preflight-clear.json"),

	/** 1.3.0: the template, blocked on disk space. */
	TENANT_PROVISIONING_PREFLIGHT_BLOCKED("tenant-provisioning-preflight-blocked.json"),

	/** 1.3.0: a selective copy of two units of U9000000000001 into U9000000000003. */
	TENANT_PROVISIONING_SUBMIT_REQUEST("tenant-provisioning-submit-request.json"),

	/** 1.3.0: U9000000000004 from the template, a typed username. */
	TENANT_PROVISIONING_SUBMIT_TEMPLATE_REQUEST("tenant-provisioning-submit-template-request.json"),

	/** 1.3.0: the selective copy queued. */
	TENANT_PROVISIONING_SUBMIT_ACCEPTED("tenant-provisioning-submit-accepted.json"),

	/** 1.3.0: the same body again: the same job, nothing new queued. */
	TENANT_PROVISIONING_SUBMIT_ALREADY_ACCEPTED("tenant-provisioning-submit-already-accepted.json"),

	/** 1.3.0: refused: reserved prefix and a taken username; nothing written. */
	TENANT_PROVISIONING_SUBMIT_REFUSED("tenant-provisioning-submit-refused.json"),

	/** 1.3.0: a running selective copy with its step, a failed template build, and an absent id. */
	TENANT_PROVISIONING_JOBS("tenant-provisioning-jobs.json"),

	/** 1.3.0: a finalized whole copy that left forge forks undone. */
	TENANT_PROVISIONING_JOBS_FINALIZED("tenant-provisioning-jobs-finalized.json"),

	/** 1.3.0: what a newer web might answer: a kind, state, failure code and field 1.3.0 does not know. Binds as UNKNOWN. */
	TENANT_PROVISIONING_JOBS_NEWER_STATE("tenant-provisioning-jobs-newer-state.json"),

	/** 1.3.0: trash's body, global user (222222, 4242). */
	TENANT_PROVISIONING_TRASH_REQUEST("tenant-provisioning-trash-request.json"),

	/** 1.3.0: the failed template build trashed, its schema dropped. */
	TENANT_PROVISIONING_TRASH_TRASHED("tenant-provisioning-trash-trashed.json"),

	/** 1.3.0: refused: the job is running. */
	TENANT_PROVISIONING_TRASH_REFUSED("tenant-provisioning-trash-refused.json"),

	/** 1.4.0: the list's body: one unit and the units below it, refused saves in a week, at least 250 ms, 20 a page. */
	SAVE_FLOW_LIST_REQUEST("save-flow-list-request.json"),

	/** 1.4.0: a page of U9000000000001's histories: one history, every event kind, more to follow. */
	SAVE_FLOW_PAGE_FOUND("save-flow-page-found.json"),

	/** 1.4.0: the list for U9000000000002, absent from this namespace. */
	SAVE_FLOW_PAGE_TENANT_ABSENT("save-flow-page-tenant-absent.json"),

	/** 1.4.0: one history found, the same as the page's, every event kind. */
	SAVE_FLOW_HISTORY_FOUND("save-flow-history-found.json"),

	/** 1.4.0: no such history in U9000000000001. */
	SAVE_FLOW_HISTORY_NOT_FOUND("save-flow-history-not-found.json"),

	/**
	 * What a newer web might answer: a trigger and an event kind 1.4.0 does not know. The trigger binds as UNRECOGNIZED,
	 * the event as {@code HarnessSaveFlowEvent.Unknown}. Not written back as is.
	 */
	SAVE_FLOW_HISTORY_NEWER_EVENT("save-flow-history-newer-event.json"),

	/** 1.4.0: a unit's settings: it sets scope and one limit, and inherits the rest from the root unit or defaults. */
	SAVE_FLOW_SETTINGS_FOUND("save-flow-settings-found.json"),

	/** 1.4.0: settings for U9000000000002, absent from this namespace. */
	SAVE_FLOW_SETTINGS_TENANT_ABSENT("save-flow-settings-tenant-absent.json"),

	/** 1.4.0: the set's body, global user (222222, 4242), the settings sample's own saveFlow, version 12. */
	SAVE_FLOW_SET_REQUEST("save-flow-set-request.json"),

	/** 1.4.0: the set's body clearing the unit's saveFlow. */
	SAVE_FLOW_SET_CLEAR_REQUEST("save-flow-set-clear-request.json"),

	/** 1.4.0: saved; the unit now at version 13. */
	SAVE_FLOW_SET_SAVED("save-flow-set-saved.json"),

	/** 1.4.0: refused as stale; the unit's current settings, at version 14. */
	SAVE_FLOW_SET_STALE("save-flow-set-stale.json"),

	/** 1.4.0: refused value; nothing written. */
	SAVE_FLOW_SET_REFUSED("save-flow-set-refused.json"),

	/** 1.4.0: check of b6p-audit-api-v2 at a pushed commit with one new tag. */
	PACKAGE_ROLLOUT_CHECK_REQUEST("package-rollout-check-request.json"),

	/** 1.5.0: the tree passed. */
	PACKAGE_ROLLOUT_CHECK_PASSED("package-rollout-check-passed.json"),

	/** 1.5.0: a tag that does not match the version, and an unresolvable dependency. */
	PACKAGE_ROLLOUT_CHECK_FAILED("package-rollout-check-failed.json"),

	/** 1.5.0: two tenants: one with two sets (branch plus a range, commit pin taken transitively), one taking it by a script's source. */
	PACKAGE_ROLLOUT_CONSUMERS("package-rollout-consumers.json"),

	/** 1.5.0: nobody in the namespace runs the package. */
	PACKAGE_ROLLOUT_CONSUMERS_NONE("package-rollout-consumers-none.json"),

	/** 1.5.0: the test and apply body for every set (sets empty). */
	PACKAGE_ROLLOUT_REQUEST("package-rollout-request.json"),

	/** 1.5.0: the test and apply body naming two sets, with no extra tags. */
	PACKAGE_ROLLOUT_REQUEST_SETS("package-rollout-request-sets.json"),

	/** 1.5.0: both sets pass, each with its plan digest and change counts. */
	PACKAGE_ROLLOUT_TEST_PASSED("package-rollout-test-passed.json"),

	/** 1.5.0: one set drifted, one in version conflict; nothing passes. */
	PACKAGE_ROLLOUT_TEST_REFUSED("package-rollout-test-refused.json"),

	/** 1.5.0: the acting user has no account in the tenant. */
	PACKAGE_ROLLOUT_TEST_TENANT_REFUSED("package-rollout-test-tenant-refused.json"),

	/** 1.5.0: what a newer web might answer: a state, refusal code and verdict 1.4.0 does not know, and extra fields. Binds as UNKNOWN. */
	PACKAGE_ROLLOUT_TEST_NEWER_STATE("package-rollout-test-newer-state.json"),

	/** 1.5.0: both sets applied at the pushed commit. */
	PACKAGE_ROLLOUT_APPLY_APPLIED("package-rollout-apply-applied.json"),

	/** 1.5.0: one set applied, one stale, one refused as unavailable. */
	PACKAGE_ROLLOUT_APPLY_INCOMPLETE("package-rollout-apply-incomplete.json"),

	/** 1.5.0: the acting user may not apply schema in the tenant. */
	PACKAGE_ROLLOUT_APPLY_REFUSED("package-rollout-apply-refused.json"),

	/** 1.5.0: a test answer where only a set's verdict is newer than this reader: the tenant state is PASSED. */
	PACKAGE_ROLLOUT_TEST_NEWER_VERDICT("package-rollout-test-newer-verdict.json"),

	/** 1.5.0: an apply answer where only a set's verdict is newer than this reader: the tenant state is APPLIED. */
	PACKAGE_ROLLOUT_APPLY_NEWER_VERDICT("package-rollout-apply-newer-verdict.json"),

	/** 1.7.0: U9000000000001's counts for every kind, three of them needing attention. */
	REPOSITORIES_SEGMENTS_FOUND("repositories-segments-found.json"),

	/** 1.7.0: the forge could not be asked; no counts. */
	REPOSITORIES_SEGMENTS_FORGE_UNAVAILABLE("repositories-segments-forge-unavailable.json"),

	/** 1.7.0: the list's body, scripts matching "visit", 25 a page, after a cursor web issued. */
	REPOSITORIES_LIST_REQUEST("repositories-list-request.json"),

	/** 1.7.0: a page of scripts: GIT and WEBDAV, a GIT script whose repository is MISSING, an ORPHAN; more to follow. */
	REPOSITORIES_PAGE_SCRIPTS("repositories-page-scripts.json"),

	/**
	 * 1.7.0: general repositories: one that two GitSites deploy from (one with no domain), an empty one, and a GitSite's
	 * BROKEN_GITSITE source.
	 */
	REPOSITORIES_PAGE_GENERAL("repositories-page-general.json"),

	/** 1.7.0: a registered knowledge base's repository, with its id, and the schema history (no clone URL). */
	REPOSITORIES_PAGE_KNOWLEDGE_BASES("repositories-page-knowledge-bases.json"),

	/** 1.7.0: the list for U9000000000002, absent from this namespace. */
	REPOSITORIES_PAGE_TENANT_ABSENT("repositories-page-tenant-absent.json"),

	/** 1.7.0: what a newer web might answer: a kind, health, publish mode and properties this contract does not
	 * know. The values bind as UNKNOWN and the properties are ignored. */
	REPOSITORIES_PAGE_NEWER("repositories-page-newer.json"),

	/** 1.7.0: the tree's body, GENERAL:portal at tag v2.1. */
	REPOSITORIES_TREE_REQUEST("repositories-tree-request.json"),

	/** 1.7.0: four files at v2.1, with the commit it named; one is a macOS Icon\r, listed though no request can name it. */
	REPOSITORIES_TREE_FOUND("repositories-tree-found.json"),

	/** 1.7.0: no such repository, ref or commit. */
	REPOSITORIES_TREE_NOT_FOUND("repositories-tree-not-found.json"),

	/** 1.7.0: the file's (and the blob's) body, index.html of GENERAL:portal by its blob sha. */
	REPOSITORIES_FILE_REQUEST("repositories-file-request.json"),

	/** 1.7.0: index.html as text. */
	REPOSITORIES_FILE_TEXT("repositories-file-text.json"),

	/** 1.7.0: a binary file: its size, no text. */
	REPOSITORIES_FILE_BINARY("repositories-file-binary.json"),

	/** 1.7.0: the create's body, a reseller user (222222, 4242) of reseller (111222, 7831). */
	REPOSITORIES_CREATE_REQUEST("repositories-create-request.json"),

	/** 1.7.0: created, empty, on master. */
	REPOSITORIES_CREATE_CHANGED("repositories-create-changed.json"),

	/** 1.7.0: the update's body, renaming portal and moving its default branch. */
	REPOSITORIES_UPDATE_REQUEST("repositories-update-request.json"),

	/** 1.7.0: the rename refused, a GitSite deploys from it. */
	REPOSITORIES_UPDATE_REFUSED("repositories-update-refused.json"),

	/** 1.7.0: the delete's body, a BlueStep super user (222222, 31). */
	REPOSITORIES_DELETE_REQUEST("repositories-delete-request.json"),

	/** 1.7.0: already gone; nothing to delete. */
	REPOSITORIES_DELETE_UNCHANGED("repositories-delete-unchanged.json"),

	/** 1.7.0: the deploy's body, portal at v2.1 as a new GitSite. */
	REPOSITORIES_DEPLOY_REQUEST("repositories-deploy-request.json"),

	/** 1.7.0: the new GitSite deploys from portal. */
	REPOSITORIES_DEPLOY_CHANGED("repositories-deploy-changed.json"),

	/** 1.7.0: refused, the ref names nothing in the repository (invalid-request on ref). */
	REPOSITORIES_DEPLOY_REFUSED("repositories-deploy-refused.json"),

	/** 1.8.0: U9000000000001's sites: a GitSite, a web site and a BlueStep One site (one with no domain). */
	REPOSITORIES_SITES_FOUND("repositories-sites-found.json"),

	/** 1.8.0: U9000000000002 is absent from this namespace; no sites. */
	REPOSITORIES_SITES_TENANT_ABSENT("repositories-sites-tenant-absent.json"),

	/** 1.8.0: what a newer web might answer: a kind this contract does not know, and an extra property. Binds as UNKNOWN. */
	REPOSITORIES_SITES_NEWER("repositories-sites-newer.json"),

	/**
	 * 1.9.0: create-custom-app's body, a BlueStep super user (222222, 31): Volunteer signup from a new volunteer-signup
	 * on master, bound to volunteers.demo.example.com.
	 */
	REPOSITORIES_CREATE_CUSTOM_APP_REQUEST("repositories-create-custom-app-request.json"),

	/** 1.9.0: made: the repository with its one seed commit, and the site deploying from it. */
	REPOSITORIES_CREATE_CUSTOM_APP_CHANGED("repositories-create-custom-app-changed.json"),

	/** 1.9.0: refused, another site has the name (Console: name-taken on name); nothing written. */
	REPOSITORIES_CREATE_CUSTOM_APP_SITE_NAME_TAKEN("repositories-create-custom-app-site-name-taken.json"),

	/** 1.9.0: refused, a site of some tenant this web serves answers on the host (Console: name-taken on domainPrefix). */
	REPOSITORIES_CREATE_CUSTOM_APP_DOMAIN_TAKEN("repositories-create-custom-app-domain-taken.json"),

	/** 1.9.0: refused, the host is one of web's reserved names (Console: invalid-request on domainPrefix). */
	REPOSITORIES_CREATE_CUSTOM_APP_INVALID_DOMAIN_PREFIX("repositories-create-custom-app-invalid-domain-prefix.json"),

	/** 1.9.0: refused, the site name web will not take (Console: invalid-request on name, the wire's siteName). */
	REPOSITORIES_CREATE_CUSTOM_APP_INVALID_NAME("repositories-create-custom-app-invalid-name.json"),

	/** 1.9.0: refused, the tenant has no primary administrator to make the site as; nothing written. */
	REPOSITORIES_CREATE_CUSTOM_APP_NO_ADMINISTRATOR("repositories-create-custom-app-no-administrator.json"),

	/** 1.9.0: a deploy to a new site refused, the tenant has no primary administrator; nothing written. */
	REPOSITORIES_DEPLOY_NO_ADMINISTRATOR("repositories-deploy-no-administrator.json"),

	/** 1.10.0: delete-custom-app's body, a BlueStep super user (222222, 31): the Volunteer signup site 120062___7. */
	REPOSITORIES_DELETE_CUSTOM_APP_REQUEST("repositories-delete-custom-app-request.json"),

	/** 1.10.0: deleted: the site, its one host, and the repository it deployed from. */
	REPOSITORIES_DELETE_CUSTOM_APP_CHANGED("repositories-delete-custom-app-changed.json"),

	/** 1.10.0: deleted, but the forge could not delete the repository: still CHANGED, repositoryDeleted false. */
	REPOSITORIES_DELETE_CUSTOM_APP_REPOSITORY_KEPT("repositories-delete-custom-app-repository-kept.json"),

	/** 1.10.0: refused, no such site, or not a GitSite (Console: NOT_FOUND site-not-found); nothing deleted. */
	REPOSITORIES_DELETE_CUSTOM_APP_SITE_NOT_FOUND("repositories-delete-custom-app-site-not-found.json"),

	/** 1.10.0: refused, another site deploys from the same repository (Console: CONFLICT gitsite-references). */
	REPOSITORIES_DELETE_CUSTOM_APP_REFERENCES("repositories-delete-custom-app-references.json"),

	/** 1.10.0: refused, the site id is malformed (Console: invalid-request on siteId); nothing deleted. */
	REPOSITORIES_DELETE_CUSTOM_APP_INVALID_SITE_ID("repositories-delete-custom-app-invalid-site-id.json"),

	/** 1.10.0: refused, the tenant has no primary administrator to run the delete as; nothing deleted. */
	REPOSITORIES_DELETE_CUSTOM_APP_NO_ADMINISTRATOR("repositories-delete-custom-app-no-administrator.json"),

	/** 1.10.0: refused, the forge could not be asked before anything was deleted; nothing deleted (not "unknown"). */
	REPOSITORIES_DELETE_CUSTOM_APP_FORGE_UNAVAILABLE("repositories-delete-custom-app-forge-unavailable.json"),

	/** 1.11.0: a BlueStep super user (222222, 31) runs capabilities, no variables, from 203.0.113.7. */
	TENANT_RELAY_REQUEST_CAPABILITIES("tenant-relay-request-capabilities.json"),

	/**
	 * 1.11.0: a reseller super user (222222, 4242) of reseller (111222, 7831) runs change-history, first page of 25,
	 * {@code after} an explicit null, from an IPv6 address.
	 */
	TENANT_RELAY_REQUEST_CHANGE_HISTORY("tenant-relay-request-change-history.json"),

	/**
	 * 1.11.0: capabilities answered: an organization administrator and Relate administrator holding ENGINEER and TECH,
	 * Relate on, the advanced features switch off, the Relate application's key for legacy links, and the
	 * organization's own object id.
	 */
	TENANT_RELAY_ANSWERED_CAPABILITIES("tenant-relay-answered-capabilities.json"),

	/** 1.11.0: change-history answered: one entry of two, a setting changed and a grant added. */
	TENANT_RELAY_ANSWERED_CHANGE_HISTORY("tenant-relay-answered-change-history.json"),

	/**
	 * 1.11.0: change-history answered in part: one entry whose modifier was refused (FORBIDDEN at
	 * history.edges.0.node.modifier, answered null), the rest read.
	 */
	TENANT_RELAY_ANSWERED_PARTIAL("tenant-relay-answered-partial.json"),

	/** 1.11.0: refused as a whole: the history's id names nothing the caller can reach (Console: NOT_FOUND). */
	TENANT_RELAY_REFUSED_NOT_FOUND("tenant-relay-refused-not-found.json"),

	/** 1.11.0: refused: the tenant's IP filter turns the browser's address away (Console: FORBIDDEN address-not-allowed). */
	TENANT_RELAY_REFUSED_ADDRESS("tenant-relay-refused-address.json"),

	/** 1.11.0: a write refused as stale, the object now at version 8 (Console: CONFLICT stale); nothing written. */
	TENANT_RELAY_REFUSED_STALE("tenant-relay-refused-stale.json"),

	/** 1.11.0: a write refused for a value its field rejects, with the tenant's message (Console: PRECONDITION). */
	TENANT_RELAY_REFUSED_PRECONDITION("tenant-relay-refused-precondition.json"),

	/** 1.11.0: the tenant's sign-in funnel would not seat the actor (Console: NOT_FOUND, no reason). */
	TENANT_RELAY_NOT_SEATED("tenant-relay-not-seated.json"),

	/** 1.11.0: this web carries no document of that id and hash (Console: UNAVAILABLE not-available). */
	TENANT_RELAY_DOCUMENT_UNKNOWN("tenant-relay-document-unknown.json"),

	/** 1.11.0: U9000000000002 absent from this namespace (Console: NOT_FOUND, no reason). */
	TENANT_RELAY_TENANT_ABSENT("tenant-relay-tenant-absent.json"),

	/** What a newer web might answer: an outcome, a refusal code and a property 1.11.0 does not know. Bind as UNKNOWN. */
	TENANT_RELAY_NEWER_OUTCOME("tenant-relay-newer-outcome.json"),

	/**
	 * 1.12.0: a BlueStep super user (222222, 31) runs a query from Console, named TenantCapabilities, no variables, from
	 * 203.0.113.7.
	 */
	TENANT_GRAPHQL_REQUEST_QUERY("tenant-graphql-request-query.json"),

	/**
	 * 1.12.0: a reseller super user (222222, 4242) of reseller (111222, 7831) runs a mutation from Console: one
	 * operation, unnamed in the call, after a fragment it spreads; an object id and its expected version, from an IPv6
	 * address.
	 */
	TENANT_GRAPHQL_REQUEST_MUTATION("tenant-graphql-request-mutation.json"),

	/**
	 * 1.12.0: the document parses but does not validate against this web's schema, typically an older web (Console:
	 * UNAVAILABLE not-available). Every other answer of a tenant GraphQL call is one of the TENANT_RELAY_ answers.
	 */
	TENANT_GRAPHQL_DOCUMENT_INVALID("tenant-graphql-document-invalid.json");

	private final String resource;

	HarnessWireSamples(String resource) {
		this.resource = resource;
	}

	/** The resource's file name, beside this class. */
	public String resource() {
		return resource;
	}

	/**
	 * The sample's JSON.
	 *
	 * @return the JSON, as UTF-8 text
	 */
	public String json() {
		try (InputStream in = Objects.requireNonNull(HarnessWireSamples.class.getResourceAsStream(resource),
				resource)) {
			return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}
