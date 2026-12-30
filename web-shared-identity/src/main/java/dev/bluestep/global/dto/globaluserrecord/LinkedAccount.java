package dev.bluestep.global.dto.globaluserrecord;

import java.net.URI;
import java.util.Locale;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * An external identity provider account linked to a global user: the OpenID Connect
 * {@code (issuer, sub)} pair, as {@code global.globaluser.linkedaccounts} holds it.
 *
 * <p>Both halves, always. {@code sub} is unique only within an issuer, so a match on the subject
 * alone would resolve one provider's user against another provider's identifier — the same hazard
 * {@link dev.bluestep.global.dto.tenantaccess.GlobalUserKey} spells out for {@code seqnum} within a
 * {@code classid}, and with the same consequence: somebody is signed in as a person they are not.</p>
 *
 * <p>Not a credential. The pair says which account at which provider this user is, and the provider
 * is what proves it — so this travels on reads, where a password never does.</p>
 *
 * @param issuer the identity provider's issuer identifier, as it appears in the ID token
 * @param sub    the provider's stable subject identifier for this user
 */
public record LinkedAccount(
		@NotBlank @Size(max = 1000) String issuer,
		@NotBlank @Size(max = 1000) String sub
) {

	/** Microsoft's issuers: {@code https://login.microsoftonline.com/{tenant id}/v2.0}. */
	private static final String MICROSOFT_ISSUER = "https://login.microsoftonline.com/";

	/** Google's issuer (6.37.0). */
	private static final String GOOGLE_ISSUER = "https://accounts.google.com";

	/**
	 * GitHub's issuer (6.66.0). GitHub sends no ID token, so this is BlueStep's own name for it, beside the account's
	 * numeric id as the {@code sub}.
	 */
	public static final String GITHUB_ISSUER = "https://github.com";

	/**
	 * The provider an issuer names, for telling a person how their account signs in (6.33.0, ruling 40):
	 * {@code microsoft} for Microsoft's issuers, {@code google} for Google's (6.37.0), {@code github} for
	 * {@link #GITHUB_ISSUER} (6.66.0), else the issuer's host, lower case, else {@code sso}. A label, never a check: which identity signs in is decided by the {@code (issuer, sub)}
	 * pair.
	 */
	public static String provider(String issuer) {
		if (issuer.startsWith(MICROSOFT_ISSUER)) {
			return "microsoft";
		}
		if (issuer.equals(GOOGLE_ISSUER) || issuer.equals("accounts.google.com")) {
			return "google";
		}
		if (issuer.equals(GITHUB_ISSUER)) {
			return "github";
		}
		try {
			String host = URI.create(issuer).getHost();
			if (host != null && !host.isBlank()) {
				return host.toLowerCase(Locale.ROOT);
			}
		}
		catch (IllegalArgumentException _) {
			// Not a URI: no host to name.
		}
		return "sso";
	}

	/** The canonical rendering used in log lines: {@code issuer#sub}. */
	@Override
	public String toString() {
		return issuer + "#" + sub;
	}
}
