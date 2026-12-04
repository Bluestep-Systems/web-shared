package dev.bluestep.harness.dto.organizationadministrator;

import jakarta.validation.constraints.Positive;

/**
 * The body of {@code POST /harness/organization-administrators/{tenantId}} (1.1.0): the global user web is to make an
 * administrator of the tenant's organization, by the key web-global holds for it. The tenant is the path's, never a
 * host's or the body's.
 *
 * <p>Plain numbers, as every harness shape is (no web-shared DTO types). A global user's key as web holds it is a
 * {@code User} key with a negative seqnum in the tenant's location; web-global's key is {@code (222222, n)} with
 * {@code n} positive. The class id travels so web can refuse a key that is not a global user's.</p>
 *
 * @param userClassid the global user's class id, 222222
 * @param userSeqnum  the global user's sequence number, positive, as web-global allocates it
 */
public record HarnessOrganizationAdministratorGrant(@Positive long userClassid, @Positive long userSeqnum) {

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
