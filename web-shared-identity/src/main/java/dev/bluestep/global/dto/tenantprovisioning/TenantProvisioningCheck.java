package dev.bluestep.global.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

/**
 * One preflight check (6.38.0), relayed from the destination's web.
 *
 * @param code       the check: {@code SOURCE_REACHABLE}, {@code SOURCE_DATABASE_VERSION}, {@code SOURCE_SCHEMA_VERSION},
 *                   {@code DISK_SPACE}, {@code CROSS_NAMESPACE}, {@code LARGE_FILES}, or {@code UNKNOWN} for one
 *                   web-global's harness contract does not know
 * @param verdict    its verdict
 * @param message    one line of plain text for a fleet super
 * @param files      {@code LARGE_FILES} only: the largest files the copy carries across databases, at most 50; empty
 *                   otherwise
 * @param filesTotal {@code LARGE_FILES} only: how many such files there are in all; 0 otherwise
 */
public record TenantProvisioningCheck(String code, TenantProvisioningCheckVerdict verdict, String message,
		List<String> files, int filesTotal) {

	/** Requires the code and message, and copies the list; an omitted one is empty. */
	public TenantProvisioningCheck {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
		verdict = verdict == null ? TenantProvisioningCheckVerdict.UNKNOWN : verdict;
		files = files == null ? List.of() : List.copyOf(files);
	}
}
