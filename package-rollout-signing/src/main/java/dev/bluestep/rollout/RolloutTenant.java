package dev.bluestep.rollout;

import java.util.Objects;
import java.util.regex.Pattern;

import dev.bluestep.harness.HarnessPaths;

/**
 * The tenant a rollout test or apply is for, as the surface's path names it and the harness's wire carries it:
 * {@code U<seqnum>}. Signed into the claims of a tenant's call ({@link RolloutCall.InTenant}), so a signature for one
 * tenant cannot drive another's.
 *
 * @param value {@code U} and a positive number, no leading zero ({@link HarnessPaths#TENANT_ID_PATTERN})
 */
public record RolloutTenant(String value) {

	private static final Pattern COMPILED = Pattern.compile(HarnessPaths.TENANT_ID_PATTERN);

	/** Requires the harness's tenant-id pattern. */
	public RolloutTenant {
		Objects.requireNonNull(value, "value");
		if (!COMPILED.matcher(value).matches()) {
			throw new IllegalArgumentException("not a tenant id");
		}
	}
}
