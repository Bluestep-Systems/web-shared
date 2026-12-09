package dev.bluestep.harness.dto.tenantprovisioning;

import jakarta.validation.constraints.Positive;

/**
 * A reseller by the key web holds it under ({@code global.association.classidreseller/seqreseller}).
 *
 * @param classid the reseller's class id, 111222
 * @param seqnum  the reseller's sequence number, positive
 */
public record HarnessResellerKey(@Positive long classid, @Positive long seqnum) {

	/** The class id of every reseller's key in web. */
	public static final long RESELLER_CLASSID = 111_222L;
}
