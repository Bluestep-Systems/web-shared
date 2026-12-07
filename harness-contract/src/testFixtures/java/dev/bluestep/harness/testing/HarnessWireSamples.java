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
	PACKAGE_PROMOTION_STATUS_SCRIPT_ABSENT("package-promotion-status-script-absent.json");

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
