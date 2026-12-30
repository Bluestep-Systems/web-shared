package dev.bluestep.global.dto.consoleglobaluser;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Base64;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;

/**
 * A linked identity as the Console shows it (from 6.13.0): its issuer, the provider that issuer belongs to, and a hint
 * of the subject. <b>Never the subject itself.</b> The {@code (issuer, sub)} pair is what signs a person in at no
 * tenant, so the Console gets enough to tell two links apart and nothing that names the account at its provider.
 *
 * @param issuer      the issuer, as stored
 * @param provider    the provider class of {@code issuer} ({@link LinkedAccountProvider#of}); one given as
 *                    {@link LinkedAccountProvider#OTHER} is worked out from the issuer again (6.66.0), because that is
 *                    how the wire names a provider an older reader does not know
 * @param subjectHint the subject's last {@value #HINT_LENGTH} characters, or empty for a subject shorter than
 *                    {@value #SHORTEST_HINTED} characters (where four would be most of it); at most
 *                    {@value #HINT_LENGTH} characters whatever the sender
 * @param id          (6.22.0, CU-1k5g91bqj9m) an opaque, stable name for this link ({@link #idOf}): what the Console
 *                    passes to unlink it. Derived from the issuer and the subject, revealing neither directly
 *                    (see {@link #idOf} for what it does not hide). Null from a web-global before 6.22.0, which
 *                    serves no unlink ({@link #optId()}), and then left off the wire. A value that is not
 *                    {@link #ID_PATTERN} binds as null too, as an unknown {@link SignInMethod} binds as UNKNOWN: a
 *                    reader never fails a whole detail over one link's id. The shape is enforced where an id is
 *                    made ({@link #idOf}) and where one is sent back: web-global's unlink route and the gateway's
 *                    {@code unlinkGlobalUserAccount} both refuse an id that is not {@link #ID_PATTERN}
 */
public record ConsoleLinkedAccount(String issuer, LinkedAccountProvider provider, String subjectHint,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable String id) {

	/** How many of the subject's trailing characters (code points) the hint carries. */
	public static final int HINT_LENGTH = 4;
	/** The shortest subject (in code points) a hint is given for: four of it must be at most half. */
	public static final int SHORTEST_HINTED = 2 * HINT_LENGTH;

	/** How many bytes of the SHA-256 the id keeps (128 bits). */
	public static final int ID_BYTES = 16;

	/** What an {@link #id} looks like: {@value #ID_BYTES} bytes, base64url without padding (22 characters). */
	public static final Pattern ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{22}");

	/**
	 * Requires every member but the id and refuses a hint longer than {@value #HINT_LENGTH} characters. An id that is
	 * not {@link #ID_PATTERN} is dropped (null), never thrown on.
	 */
	public ConsoleLinkedAccount {
		Objects.requireNonNull(issuer, "issuer");
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(subjectHint, "subjectHint");
		if (subjectHint.codePointCount(0, subjectHint.length()) > HINT_LENGTH) {
			throw new IllegalArgumentException("A subject hint is at most " + HINT_LENGTH + " characters");
		}
		if (provider == LinkedAccountProvider.OTHER) {
			provider = LinkedAccountProvider.of(issuer);
		}
		if (id != null && !isWellFormedId(id)) {
			id = null;
		}
	}

	/** A link as a web-global before 6.22.0 shows it: no id. */
	public ConsoleLinkedAccount(String issuer, LinkedAccountProvider provider, String subjectHint) {
		this(issuer, provider, subjectHint, null);
	}

	/** {@code account} as the Console may see it: the subject reduced to its hint, and its opaque id. */
	public static ConsoleLinkedAccount of(LinkedAccount account) {
		return new ConsoleLinkedAccount(account.issuer(), LinkedAccountProvider.of(account.issuer()),
				hint(account.sub()), idOf(account));
	}

	/** Whether {@code id} has the shape of an {@link #id} ({@link #ID_PATTERN}), for a side an id is sent back to. */
	public static boolean isWellFormedId(String id) {
		return ID_PATTERN.matcher(id).matches();
	}

	/** {@link #id}, as an {@code Optional}: empty from a web-global before 6.22.0, or for one not of its shape. */
	public Optional<String> optId() {
		return Optional.ofNullable(id);
	}

	/**
	 * The opaque id of a link (6.22.0): base64url, unpadded, of the first {@value #ID_BYTES} bytes of SHA-256 over the
	 * issuer's UTF-8, one NUL byte, then the subject's UTF-8. Stable (a pure function of the pair), distinct across
	 * issuers for one subject (the issuer is hashed in, and the NUL keeps {@code ("a", "bc")} apart from
	 * {@code ("ab", "c")}: neither half of a stored pair is blank, and an issuer holding a NUL is not a URL).
	 *
	 * <p>It hides the subject from a reader who does not already know it, and that is all: the hash is unkeyed, so
	 * anyone holding a candidate {@code (issuer, subject)} pair (a known e-mail address at Google, say) can compute
	 * the id and confirm that the account carries that link. Ruling "keep SHA-256, soften the docs".</p>
	 */
	public static String idOf(LinkedAccount account) {
		MessageDigest sha256;
		try {
			sha256 = MessageDigest.getInstance("SHA-256");
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("Every Java runtime has SHA-256", e);
		}
		sha256.update(account.issuer().getBytes(StandardCharsets.UTF_8));
		sha256.update((byte) 0);
		sha256.update(account.sub().getBytes(StandardCharsets.UTF_8));
		return Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(sha256.digest(), ID_BYTES));
	}

	/** The last {@value #HINT_LENGTH} code points of {@code sub}, or empty when it is too short to hint at. */
	static String hint(String sub) {
		int points = sub.codePointCount(0, sub.length());
		if (points < SHORTEST_HINTED) {
			return "";
		}
		return sub.substring(sub.offsetByCodePoints(0, points - HINT_LENGTH));
	}
}
