package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;

/**
 * Where a job is in its engine's phases (6.38.0), as the destination's web last said.
 *
 * @param code  the phase's code ({@code QUEUED}, {@code COPYING_DATABASE}, …); show {@link #label} for one not known
 * @param label the phase in words
 * @param index how many phases are done
 * @param total how many phases this kind of job has
 */
public record TenantProvisioningPhase(String code, String label, int index, int total) {

	/** Requires the code and label. */
	public TenantProvisioningPhase {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(label, "label");
	}
}
