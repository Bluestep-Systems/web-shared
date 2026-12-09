package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * One reason web refused a tenant-provisioning operation (1.3.0).
 *
 * @param code    the reason, for a client to branch on; {@link HarnessProvisioningRefusalCode#UNKNOWN} only as a
 *                reader's binding of a newer one
 * @param message the reason as one line of plain text for a fleet super, at most {@value #MAX_MESSAGE} characters:
 *                never HTML, a stack trace, a SQL statement or a credential ({@link #SENTENCE})
 */
public record HarnessProvisioningRefusal(
		@NotNull HarnessProvisioningRefusalCode code,
		@NotNull @Size(max = MAX_MESSAGE) @Pattern(regexp = SENTENCE) String message) {

	/** The longest message on this surface, as web-global stores it. */
	public static final int MAX_MESSAGE = 500;

	/**
	 * What every message on this surface is: one line, with no {@code <}. A stack trace (many lines) or markup cannot
	 * pass; web writes "more than", not a bracket.
	 */
	public static final String SENTENCE = "^[^\\r\\n<]*$";

	/** Requires both. */
	public HarnessProvisioningRefusal {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
	}
}
