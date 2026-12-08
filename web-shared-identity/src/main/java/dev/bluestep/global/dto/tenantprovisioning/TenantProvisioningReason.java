package dev.bluestep.global.dto.tenantprovisioning;

/**
 * Why something about a create or copy cannot be done, or what went wrong with a job (6.38.0): a code to branch on
 * and a sentence to show. The sentence is one line of plain text, never HTML or a stack trace: web's own sentence when
 * the destination's web gave one, web-global's otherwise.
 *
 * @param code    the reason; {@link TenantProvisioningReasonCode#UNKNOWN} for one this consumer does not know
 * @param message the sentence for a fleet super
 */
public record TenantProvisioningReason(TenantProvisioningReasonCode code, String message) {

	/** An omitted code or message binds to null whatever the null-marking says; read as UNKNOWN and "". */
	public TenantProvisioningReason {
		code = code == null ? TenantProvisioningReasonCode.UNKNOWN : code;
		message = message == null ? "" : message;
	}
}
