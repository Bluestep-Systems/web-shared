package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Something a finalized job left undone (1.3.0); the tenant is live regardless.
 *
 * @param code    what was left; UNKNOWN only as a reader's binding of a newer one
 * @param message one line of plain text, at most {@value HarnessProvisioningRefusal#MAX_MESSAGE} characters
 */
public record HarnessJobWarning(
		@NotNull HarnessJobWarningCode code,
		@NotNull @Size(max = HarnessProvisioningRefusal.MAX_MESSAGE) @Pattern(regexp = HarnessProvisioningRefusal.SENTENCE) String message) {

	/** Requires both. */
	public HarnessJobWarning {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
	}
}
