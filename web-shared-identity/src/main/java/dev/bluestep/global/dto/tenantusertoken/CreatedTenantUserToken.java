package dev.bluestep.global.dto.tenantusertoken;

/**
 * A tenant user's token just minted (from 6.28.0): the {@code 201} of
 * {@code POST /tenant-user-tokens/{tenantSeqnum}/users/{userSeqnum}}. {@link #rawToken} is the raw
 * secret ({@code b6p_t_} from 6.31.0, {@code b6pt_} before), and this answer is the only time it is ever returned.
 *
 * @param rawToken the raw secret, {@code b6p_t_…}
 * @param token    the token as it is now listed
 */
public record CreatedTenantUserToken(String rawToken, TenantUserTokenResponse token) {

	/** Every component but {@link #rawToken}, which a log line must never receive. */
	@Override
	public String toString() {
		return "CreatedTenantUserToken[rawToken=<redacted>, token=" + token + "]";
	}
}
