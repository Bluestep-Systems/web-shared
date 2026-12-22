package dev.bluestep.harness;

/**
 * Where the harness's operations live on web's harness port, spelled once for web's controllers and web-global's
 * client. A holder of constants.
 */
public final class HarnessPaths {

	/** The handshake: {@code GET}, answered by web's negotiation filter. */
	public static final String HANDSHAKE = "/harness/contract";

	/** What every harness data path starts with; the next segment is the operation's. */
	public static final String STABLE_PREFIX = "/harness/";

	/** The segment of {@code GET /harness/tenant-knowledge-base-rows/{tenantId}} (1.0.0). */
	public static final String TENANT_KNOWLEDGE_BASE_ROWS = "tenant-knowledge-base-rows";

	/**
	 * The segment of {@code POST /harness/organization-administrators/{tenantId}} (1.1.0, CU-1k5g91btqyn): make one
	 * global user an administrator of the tenant's organization. Its body is
	 * {@code dev.bluestep.harness.dto.organizationadministrator.HarnessOrganizationAdministratorGrant}. A web that
	 * offers 1.1.0 in its handshake serves it, which is how web-global tells whether a tenant's web can take the grant.
	 */
	public static final String ORGANIZATION_ADMINISTRATORS = "organization-administrators";

	/**
	 * The segment of the package-promotion operations (1.2.0, CU-1k5g91bu38u): {@code /harness/package-promotion/{tenantId}/}
	 * and an operation segment below. A web that offers 1.2.0 in its handshake serves them.
	 */
	public static final String PACKAGE_PROMOTION = "package-promotion";

	/** {@code POST .../prepare}: the pre-flight; body {@code HarnessPrepareRequest}, answer {@code HarnessPrepareOutcome}. */
	public static final String PROMOTION_PREPARE = "prepare";

	/** {@code POST .../assign-alt-ids}: body {@code HarnessAssignAltIdsRequest}, answer {@code HarnessAssignAltIdsOutcome}. */
	public static final String PROMOTION_ASSIGN_ALT_IDS = "assign-alt-ids";

	/** {@code POST .../test}: body {@code HarnessTestRequest}, answer {@code HarnessTestOutcome}. */
	public static final String PROMOTION_TEST = "test";

	/** {@code POST .../commit}: body {@code HarnessCommitRequest}, answer {@code HarnessCommitOutcome}. */
	public static final String PROMOTION_COMMIT = "commit";

	/** {@code POST .../finish}: body {@code HarnessFinishRequest}, answer {@code HarnessFinishOutcome}. */
	public static final String PROMOTION_FINISH = "finish";

	/** {@code GET .../status?classid=&seqnum=}: answer {@code HarnessPromotionStatus}; reads, so no acting user. */
	public static final String PROMOTION_STATUS = "status";

	/**
	 * The segment of the tenant-provisioning operations (1.3.0, CU-1k5g91bucgw): {@code /harness/tenant-provisioning/}
	 * and an operation segment below. Namespace-scoped: most operations name no tenant, since the tenant they make does
	 * not exist yet. A web that offers 1.3.0 in its handshake serves them. Shapes in
	 * {@code dev.bluestep.harness.dto.tenantprovisioning}.
	 */
	public static final String TENANT_PROVISIONING = "tenant-provisioning";

	/** {@code GET .../namespace}: answer {@code HarnessProvisioningNamespace}. */
	public static final String PROVISIONING_NAMESPACE = "namespace";

	/** {@code GET .../sources/{tenantId}}: answer {@code HarnessProvisioningSource}. */
	public static final String PROVISIONING_SOURCES = "sources";

	/**
	 * {@code GET .../usernames?name=<username>[&source=<tenantId>]} ({@link #PROVISIONING_NAME_PARAM},
	 * {@link #PROVISIONING_SOURCE_PARAM}): answer {@code HarnessUsernameCheck}.
	 */
	public static final String PROVISIONING_USERNAMES = "usernames";

	/** {@code GET .../preflight[?source=<tenantId>]} ({@link #PROVISIONING_SOURCE_PARAM}): answer {@code HarnessPreflight}. */
	public static final String PROVISIONING_PREFLIGHT = "preflight";

	/**
	 * {@code POST .../jobs}: body {@code HarnessProvisioningRequest}, answer {@code HarnessProvisioningAccepted}.
	 * {@code GET .../jobs?id=<requestId>&id=…} ({@link #PROVISIONING_ID_PARAM}, 1 to {@link #MAX_JOB_IDS}): answer
	 * {@code HarnessProvisioningJobs}.
	 */
	public static final String PROVISIONING_JOBS = "jobs";

	/**
	 * {@code POST .../jobs/{requestId}/trash}: body {@code HarnessTrashRequest}, answer {@code HarnessTrashOutcome}.
	 */
	public static final String PROVISIONING_TRASH = "trash";

	/** The query parameter naming a source tenant, {@code U<number>}: absent for the template. */
	public static final String PROVISIONING_SOURCE_PARAM = "source";

	/** The query parameter of {@link #PROVISIONING_USERNAMES}: the username asked about. */
	public static final String PROVISIONING_NAME_PARAM = "name";

	/** The query parameter of the jobs status, repeated: a request id. */
	public static final String PROVISIONING_ID_PARAM = "id";

	/** The most request ids one jobs status call asks about. */
	public static final int MAX_JOB_IDS = 50;

	/**
	 * The segment of the package-rollout operations (1.5.0, CU-1k5g91buutk) that name a tenant: {@code /harness/package-rollout/{tenantId}/}
	 * and an operation segment below. A web that offers 1.5.0 in its handshake serves them, with the two namespace-scoped
	 * operations {@link #PACKAGE_CHECK} and {@link #PACKAGE_CONSUMERS}. Shapes in
	 * {@code dev.bluestep.harness.dto.packagerollout}.
	 */
	public static final String PACKAGE_ROLLOUT = "package-rollout";

	/** {@code POST .../test}: body {@code HarnessRolloutRequest}, answer {@code HarnessRolloutTestOutcome}; writes nothing. */
	public static final String ROLLOUT_TEST = "test";

	/** {@code POST .../apply}: body {@code HarnessRolloutRequest}, answer {@code HarnessRolloutApplyOutcome}. */
	public static final String ROLLOUT_APPLY = "apply";

	/**
	 * The segment of {@code POST /harness/package-check} (1.5.0): tenant-free and without an acting user, so any web of the
	 * namespace answers; body {@code HarnessPackageCheckRequest}, answer {@code HarnessPackageCheckOutcome}. Writes nothing.
	 */
	public static final String PACKAGE_CHECK = "package-check";

	/**
	 * The segment of {@code GET /harness/package-consumers?package=<repo>} ({@link #PACKAGE_PARAM}, 1.5.0): per namespace,
	 * no tenant and no acting user; answer {@code HarnessPackageConsumers}.
	 */
	public static final String PACKAGE_CONSUMERS = "package-consumers";

	/** The query parameter of {@link #PACKAGE_CONSUMERS}: the package repository's name. */
	public static final String PACKAGE_PARAM = "package";

	/**
	 * A request id as the harness takes it (1.3.0): a lowercase UUID, web-global's id for a provisioning request and
	 * the id web gives its job. Anything else is a {@code 400}.
	 */
	public static final String REQUEST_ID_PATTERN = "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$";

	/**
	 * The segment of the save flow operations (1.4.0, CU-1k5g91bucbb): {@code /harness/save-flow/{tenantId}/} and an
	 * operation segment below. For BlueStep super users in Console: a tenant's save histories, unredacted, and a unit's
	 * {@code saveFlow} settings. A web that offers 1.4.0 in its handshake serves them. Shapes in
	 * {@code dev.bluestep.harness.dto.saveflow}.
	 */
	public static final String SAVE_FLOW = "save-flow";

	/**
	 * {@code POST .../histories}: one page of the tenant's save histories, newest first; body
	 * {@code HarnessSaveFlowListRequest}, answer {@code HarnessSaveFlowPage}. A read (POST for its typed filter), so no
	 * acting user.
	 */
	public static final String SAVE_FLOW_HISTORIES = "histories";

	/**
	 * {@code GET .../history?id=<uuid>} ({@link #SAVE_FLOW_ID_PARAM}): one save history, events included; answer
	 * {@code HarnessSaveFlowLookup}.
	 */
	public static final String SAVE_FLOW_HISTORY = "history";

	/**
	 * {@code GET .../settings[?unit=<unitId>]} ({@link #SAVE_FLOW_UNIT_PARAM}, the root unit when absent): a unit's own
	 * and effective {@code saveFlow}; answer {@code HarnessSaveFlowSettings}.
	 */
	public static final String SAVE_FLOW_SETTINGS = "settings";

	/**
	 * {@code POST .../set-settings}: replace or clear a unit's own {@code saveFlow}, refused when stale; body
	 * {@code HarnessSetSaveFlowRequest}, answer {@code HarnessSetSaveFlowOutcome}.
	 */
	public static final String SAVE_FLOW_SET_SETTINGS = "set-settings";

	/** The query parameter of {@link #SAVE_FLOW_HISTORY}: the history's id, a uuid. */
	public static final String SAVE_FLOW_ID_PARAM = "id";

	/** The optional query parameter of {@link #SAVE_FLOW_SETTINGS}: the unit's id, web's key text. */
	public static final String SAVE_FLOW_UNIT_PARAM = "unit";

	/**
	 * The segment of the repositories operations (CU-1k5g91bv3nv, Console Repositories): {@code /harness/repositories/{tenantId}/}
	 * and an operation segment below. For BlueStep super users and reseller users in Console, whose scope web-global
	 * re-derives from the organization id on every call: a tenant's forge repositories joined to its records, their
	 * trees and files, and its general repositories' management. A web that offers the version introducing them in its
	 * handshake serves them. Shapes in {@code dev.bluestep.harness.dto.repositories}.
	 */
	public static final String REPOSITORIES = "repositories";

	/** {@code GET .../segments}: each kind's counts; answer {@code HarnessRepositorySegments}. */
	public static final String REPOSITORIES_SEGMENTS = "segments";

	/**
	 * {@code POST .../list}: one page of one kind's repositories; body {@code HarnessRepositoryListRequest}, answer
	 * {@code HarnessRepositoryPage}. A read (POST for its typed body), so no acting user.
	 */
	public static final String REPOSITORIES_LIST = "list";

	/** {@code POST .../tree}: body {@code HarnessRepositoryTreeRequest}, answer {@code HarnessRepositoryTree}. */
	public static final String REPOSITORIES_TREE = "tree";

	/** {@code POST .../file}: body {@code HarnessRepositoryFileRequest}, answer {@code HarnessRepositoryFileLookup}. */
	public static final String REPOSITORIES_FILE = "file";

	/**
	 * {@code POST .../blob}: body {@code HarnessRepositoryFileRequest}, answer the blob's raw bytes, streamed as
	 * {@code application/octet-stream} with {@code nosniff} (never JSON); the status codes are on
	 * {@code HarnessRepositoryFileLookup}.
	 */
	public static final String REPOSITORIES_BLOB = "blob";

	/** {@code POST .../create}: body {@code HarnessCreateGeneralRepositoryRequest}, answer {@code HarnessRepositoryWriteOutcome}. */
	public static final String REPOSITORIES_CREATE = "create";

	/** {@code POST .../update}: body {@code HarnessUpdateGeneralRepositoryRequest}, answer {@code HarnessRepositoryWriteOutcome}. */
	public static final String REPOSITORIES_UPDATE = "update";

	/** {@code POST .../delete}: body {@code HarnessDeleteGeneralRepositoryRequest}, answer {@code HarnessRepositoryWriteOutcome}. */
	public static final String REPOSITORIES_DELETE = "delete";

	/** {@code POST .../deploy-gitsite}: body {@code HarnessDeployGitSiteRequest}, answer {@code HarnessDeployGitSiteOutcome}. */
	public static final String REPOSITORIES_DEPLOY_GITSITE = "deploy-gitsite";

	/**
	 * {@code GET .../sites} (1.8.0): the tenant's sites of every kind, trashed ones excluded; answer
	 * {@code HarnessTenantSites}. A read with no body, as {@code segments} is.
	 */
	public static final String REPOSITORIES_SITES = "sites";

	/**
	 * {@code POST .../create-custom-app} (1.9.0): a general repository and a GitSite deploying from it, together; body
	 * {@code HarnessCreateCustomAppRequest}, answer {@code HarnessCreateCustomAppOutcome}. Only a web offering 1.9.0
	 * serves it.
	 */
	public static final String REPOSITORIES_CREATE_CUSTOM_APP = "create-custom-app";

	/**
	 * {@code POST .../delete-custom-app} (1.10.0): a GitSite, every domain filed under it, and the general repository it
	 * deploys from; body {@code HarnessDeleteCustomAppRequest}, answer {@code HarnessDeleteCustomAppOutcome}. Only a web
	 * offering 1.10.0 serves it.
	 */
	public static final String REPOSITORIES_DELETE_CUSTOM_APP = "delete-custom-app";

	/**
	 * The segment of {@code POST /harness/tenant-relay/{tenantId}} (1.11.0, Console tenant administration): run one
	 * reviewed GraphQL document of the relay registry ({@code dev.bluestep.harness.relay.HarnessRelayRegistry}) on the
	 * tenant as the acting global user; body {@code HarnessTenantRelayRequest}, answer {@code HarnessTenantRelayAnswer}
	 * (package {@code dev.bluestep.harness.dto.tenantrelay}). Only a web offering 1.11.0 serves it.
	 *
	 * @deprecated since 1.12.0: {@link #TENANT_GRAPHQL} replaces it (the relay model ruling of 2026-12-21). It stays
	 *             until web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
	 */
	@Deprecated(since = "1.12.0", forRemoval = true)
	public static final String TENANT_RELAY = "tenant-relay";

	/**
	 * The segment of {@code POST /harness/tenant-graphql/{tenantId}} (1.12.0, Console tenant administration): run one
	 * GraphQL operation, sent as text, on the tenant's own schema as the acting global user; body
	 * {@code HarnessTenantGraphQlRequest}, answer {@code HarnessTenantRelayAnswer} (package
	 * {@code dev.bluestep.harness.dto.tenantrelay}). Only a web offering 1.12.0 serves it. It replaces
	 * {@link #TENANT_RELAY}: the tenant's own permission checks are the guard, not a registry of reviewed documents.
	 */
	public static final String TENANT_GRAPHQL = "tenant-graphql";

	/**
	 * A tenant id as the harness takes it: {@code U} and a positive number without leading zeros, as web names a
	 * tenant's schema. Anything else is a {@code 400}.
	 */
	public static final String TENANT_ID_PATTERN = "^U[1-9][0-9]{0,18}$";

	private HarnessPaths() {
	}
}
