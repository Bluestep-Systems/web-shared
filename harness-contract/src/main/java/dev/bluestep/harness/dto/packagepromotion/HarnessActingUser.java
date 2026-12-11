package dev.bluestep.harness.dto.packagepromotion;

import jakarta.validation.constraints.Positive;

/**
 * The global user a package operation runs as (R-78), by the key web-global holds for it. web resolves that user's
 * account in the tenant (a {@code User} key with the negated seqnum, as for the organization-administrator grant)
 * and runs the operation as it, so tenant rights and the schema history audit belong to the real person. Since 1.4.0
 * also the actor of the save flow settings write ({@code dev.bluestep.harness.dto.saveflow.HarnessSetSaveFlowRequest}).
 * Also the user of the repositories writes' actor ({@code dev.bluestep.harness.dto.repositories.HarnessRepositoryActor}),
 * which adds the role and reseller the gateway held them to.
 *
 * @param userClassid the global user's class id, 222222
 * @param userSeqnum  the global user's sequence number, positive, as web-global allocates it
 */
public record HarnessActingUser(@Positive long userClassid, @Positive long userSeqnum) {

	/** The class id of every global user's key in web-global ({@code GlobalUser.CLASSID}). */
	public static final long GLOBAL_USER_CLASSID = 222_222L;

	/**
	 * The seqnum web keys the same account by in a tenant: the negation of web-global's.
	 *
	 * @return {@code -userSeqnum}
	 */
	public long tenantSeqnum() {
		return -userSeqnum;
	}
}
