package dev.bluestep.global.dto.tenantrequest;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * {@code POST /tenant-requests/{id}/decline} (6.64.0): a true super declines a request. {@link #toString()} leaves the
 * reason out.
 *
 * @param reason what the person who asked reads, at most {@link TenantRequestCreate#MAX_TEXT} characters; absent for none
 */
public record TenantRequestDecline(@Nullable String reason) {

	/** {@link #reason}, as an {@code Optional}. */
	public Optional<String> optReason() {
		return Optional.ofNullable(reason);
	}

	/** Never the reason. */
	@Override
	public String toString() {
		return "TenantRequestDecline[reason=<redacted>]";
	}
}
