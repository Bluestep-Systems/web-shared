package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Why a job failed (1.3.0), fit to show a fleet super. web classifies the failure by its exception's type, and writes a
 * fixed sentence or one it builds from names and sizes only ("Cannot copy U… into b6p-07: its database volume has
 * 41.2 GiB free of 500.0 GiB, …"). Never web's stored error column, never a stack trace.
 *
 * @param code    the reason, for a client to branch on; UNKNOWN only as a reader's binding of a newer one
 * @param message one line of plain text, at most {@value HarnessProvisioningRefusal#MAX_MESSAGE} characters; for
 *                {@code ENGINE_FAILED}, "The copy failed while &lt;phase label&gt;. The details are in web's log for job
 *                &lt;requestId&gt;."
 */
public record HarnessJobFailure(
		@NotNull HarnessJobFailureCode code,
		@NotNull @Size(max = HarnessProvisioningRefusal.MAX_MESSAGE) @Pattern(regexp = HarnessProvisioningRefusal.SENTENCE) String message) {

	/** Requires both. */
	public HarnessJobFailure {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
	}
}
