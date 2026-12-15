package dev.bluestep.harness.dto.repositories;

import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

/**
 * The repositories wire's input rules, spelled once for web, web-global and the request records' constraints: each
 * rule is a regular expression (for {@code @Pattern}) and a predicate over it. They are web's own rules
 * ({@code myassn.spring.controllers.GitController}, {@code myassn.git.GitRoute.General},
 * {@code myassn.forge.ForgeRepo}), copied, not shared, so this line stays independent of web's. A holder of constants.
 *
 * <p>Every pattern runs with {@code DOTALL} and anchors both ends, so no line terminator slips past a {@code .*}
 * look-ahead.</p>
 *
 * <p>Display values ({@link #DISPLAY_PATH_PATTERN}, {@link #DISPLAY_REF_PATTERN}) are untrusted text: Console and the
 * gateway escape them when rendering (bidi and format characters such as U+202E, and control characters, shown
 * visibly, never applied) and never log them raw.</p>
 */
public final class HarnessRepositoryRules {

	/** A git object id as this wire takes it: 40 lowercase hex digits (web's {@code GitController.SHA}). */
	public static final String SHA_PATTERN = "^[0-9a-f]{40}$";

	/**
	 * A branch or tag name (or a full commit sha) as web names it to the forge: a letter or digit, then up to 199
	 * letters, digits, {@code .}, {@code _}, {@code /} or {@code -}, and never {@code ..} (web's {@code GitController.REF}
	 * and its {@code requireValidRef}). No leading dash, no space or control character.
	 */
	public static final String REF_PATTERN = "(?s)^(?!.*\\.\\.)[A-Za-z0-9][A-Za-z0-9._/-]{0,199}$";

	/**
	 * A branch or tag name a write sets or deploys (1.9.0): {@link #REF_PATTERN} plus git's own rule
	 * ({@code git check-ref-format}), so a name git would refuse never reaches the forge, and a write never fails after
	 * the repository exists. Over {@link #REF_PATTERN}: no {@code //}, no trailing {@code /} or {@code .}, no path part
	 * starting with {@code .} or ending in {@code .lock}. The rest of git's rule needs no clause of its own, because the
	 * characters it names are outside {@link #REF_PATTERN}'s class: space, control characters,
	 * {@code ~ ^ : ? * [ \} and {@code @} (so <code>@&#123;</code> and a bare {@code @} are refused), and a leading
	 * {@code /}. A full commit sha passes, as do {@code HEAD} and {@code refs/heads/...}: a deploy may name them.
	 * {@link #NEW_BRANCH_PATTERN} is stricter, for a branch a create makes.
	 *
	 * <p>For an update's {@code defaultBranch} and a deploy's {@code ref}; a create's {@code branch} is held to
	 * {@link #NEW_BRANCH_PATTERN}.
	 * It newly refuses no branch or tag git can hold (git made each by this rule), so no deploy of a real ref that
	 * {@link #REF_PATTERN} took is refused. Reads ({@code tree}) keep {@link #REF_PATTERN}; answers keep
	 * {@link #DISPLAY_REF_PATTERN}. Console's own check is bluestep-net's {@code isGitRefName}, the same rule.</p>
	 */
	public static final String BRANCH_PATTERN = "(?s)^(?!.*\\.\\.)(?!.*//)(?!.*[/.]$)(?!.*/\\.)"
		+ "(?!.*\\.lock(?:/|$))[A-Za-z0-9][A-Za-z0-9._/-]{0,199}$";

	/**
	 * The branch a create makes and starts a repository on (1.9.0, {@code create-custom-app}'s {@code branch}):
	 * {@link #BRANCH_PATTERN}, and not a name git would read as something else: never {@code HEAD}, never 40 hex digits
	 * (either case: it reads as a commit), never starting {@code refs/}. A deploy's {@code ref} keeps
	 * {@link #BRANCH_PATTERN}, which takes all three.
	 */
	public static final String NEW_BRANCH_PATTERN = "(?s)^(?!HEAD$)(?![0-9A-Fa-f]{40}$)(?!refs/)"
		+ "(?!.*\\.\\.)(?!.*//)(?!.*[/.]$)(?!.*/\\.)(?!.*\\.lock(?:/|$))[A-Za-z0-9][A-Za-z0-9._/-]{0,199}$";

	/** The longest path the wire takes, in characters. */
	public static final int MAX_PATH_LENGTH = 4096;

	/**
	 * A path inside a repository, as a request names one: relative (no leading {@code /}), no empty segment ({@code //}
	 * or a trailing {@code /}), no {@code .} or {@code ..} segment, and no NUL, C0 or C1 control character, DEL, or line
	 * or paragraph separator; 1 to {@value #MAX_PATH_LENGTH} characters.
	 *
	 * <p>Stricter than git: git stores paths with tab, CR, LF, C1 characters or U+2028 (a macOS {@code Icon\r} file,
	 * for one). Answers carry such paths as git holds them ({@link #DISPLAY_PATH_PATTERN}); a request may not name
	 * them, so such a file shows in a tree but cannot be opened or downloaded through Console.</p>
	 */
	public static final String PATH_PATTERN = "(?s)^(?!/)(?!.*//)(?!.*/$)(?!(?:.*/)?\\.{1,2}(?:/|$))"
		+ "[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]{1,4096}$";

	/**
	 * A path as an answer carries it, whatever git holds: 1 to {@value #MAX_PATH_LENGTH} characters with no NUL (git
	 * cannot store one). Shown to people, never fed back into a request without passing {@link #PATH_PATTERN}.
	 */
	public static final String DISPLAY_PATH_PATTERN = "(?s)^[^\\x00]{1,4096}$";

	/** The longest ref an answer carries, in characters. */
	public static final int MAX_DISPLAY_REF_LENGTH = 1024;

	/**
	 * A branch or tag name as an answer carries it, whatever the forge holds ({@code fix#12} and {@code mäin} are git
	 * branches {@link #REF_PATTERN} refuses): 1 to {@value #MAX_DISPLAY_REF_LENGTH} characters with no C0 control
	 * character or DEL (git refuses those in refs). A request may name only what {@link #REF_PATTERN} takes.
	 */
	public static final String DISPLAY_REF_PATTERN = "(?s)^[^\\x00-\\x1F\\x7F]{1,1024}$";

	/**
	 * A DNS host name, without anchors, for composing: dot-separated labels of lowercase letters, digits and inner
	 * {@code -}, at most 253 characters.
	 */
	public static final String HOST = "(?=[a-z0-9.-]{1,253}(?![a-z0-9.-]))[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?"
		+ "(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)*";

	/**
	 * The host a new site is bound to (1.9.0, {@code create-custom-app}): a whole {@link #HOST} of at least two labels,
	 * at most 253 characters, lower case, no scheme, port, trailing dot or wildcard, whose last label is shaped as a
	 * public top-level domain: 2 to 63 letters, or a punycode label ({@code xn--...}). Punycode is taken in every label,
	 * so an internationalised name travels in its ASCII form. So it is never an IP literal ({@code 10.0.0.1},
	 * {@code 169.254.169.254}), never an all-numeric or digit-bearing last label ({@code 0x7f.1}, {@code web.b6p-01}),
	 * and never under a cluster-internal suffix: {@code .local} (with {@code .cluster.local}), {@code .internal},
	 * {@code .svc}.
	 *
	 * <p>web-global composes it, {@code <domainPrefix>.<the reseller's default domain>}; web checks only this shape, its
	 * own reserved names, and that no site of any tenant it serves already answers on it.</p>
	 */
	public static final String SITE_HOST_PATTERN = "^(?=[a-z0-9-]+\\.)"
		+ "(?!.*\\.(?:local|internal|svc)$)"
		+ "(?=.*\\.(?:[a-z]{2,63}|xn--[a-z0-9-]{1,59})$)" + HOST + "$";

	/**
	 * A clone URL as an answer carries it: {@code https://}, a host by {@link #HOST}, an optional port, then a path with
	 * no white space, control character, {@code @}, {@code ?} or {@code #}. The port is 1 to 65535. So no userinfo (no
	 * {@code https://user:TOKEN@host/...}), no query and no fragment can travel, and nothing secret is in a clone URL.
	 */
	public static final String CLONE_URL_PATTERN = "(?s)^https://" + HOST
		+ "(?::(?:6553[0-5]|655[0-2][0-9]|65[0-4][0-9]{2}|6[0-4][0-9]{3}|[1-5][0-9]{4}|[1-9][0-9]{0,3}))?"
		+ "(?:/[^\\s\\x00-\\x1F\\x7F-\\x9F@?#]*)?$";

	/**
	 * A general repository's name (web's {@code GitRoute.General.isValidName}): lowercase letters, digits, {@code .},
	 * {@code _}, {@code -}; starts and ends with a letter or digit; at most 100 characters; never script-shaped
	 * ({@code <digits>___<digits>}) and never ending in {@code .git}.
	 */
	public static final String GENERAL_NAME_PATTERN = "(?s)^(?!.*\\.git$)(?![0-9]+___[0-9]+$)[a-z0-9](?:[a-z0-9._-]{0,98}[a-z0-9])?$";

	/**
	 * Any repository's name as the forge holds it (web's {@code ForgeRepo} baseline, tightened): one segment of 1 to 100
	 * letters, digits, {@code .}, {@code _} or {@code -}, never {@code .} or {@code ..}, never starting with {@code -},
	 * never ending in {@code .git}, {@code .wiki}, {@code .rss} or {@code .atom}. A name that passes is one path segment
	 * and cannot address a resource outside its org, nor read as an option.
	 *
	 * <p>Every name BlueStep makes passes (each namespace's own rule starts with a letter or digit); web leaves out of a
	 * list, and of the counts, a repository someone made on the forge by hand whose name this refuses, since no id could
	 * address it safely.</p>
	 */
	public static final String FORGE_NAME_PATTERN = "(?s)^(?!\\.{1,2}$)(?!-)(?!.*\\.(?:git|wiki|rss|atom)$)[A-Za-z0-9._-]{1,100}$";

	/** The separator between a repository id's kind and its name; never a forge name character. */
	public static final char ID_SEPARATOR = ':';

	/**
	 * A repository id ({@link HarnessRepositoryId}): a kind's wire name (upper-case letters and {@code _}, so a newer
	 * web's kind still binds), {@value #ID_SEPARATOR}, and a name by {@link #FORGE_NAME_PATTERN}.
	 */
	public static final String ID_PATTERN = "(?s)^[A-Z][A-Z_]{0,39}:(?!\\.{1,2}$)(?!-)(?!.*\\.(?:git|wiki|rss|atom)$)[A-Za-z0-9._-]{1,100}$";

	/**
	 * A GitSite's id as this wire names it: web's key text of the site, {@code <classid>___<seqnum>}, schema-free; web
	 * resolves it in the path's tenant only. Each half is positive and bounded so it parses without overflow: the
	 * class id at most 9 digits (an {@code int}), the seqnum at most 18 (a {@code long}).
	 */
	public static final String SITE_ID_PATTERN = "^[1-9][0-9]{0,8}___[1-9][0-9]{0,17}$";

	/** The longest name a new GitSite takes. */
	public static final int MAX_SITE_NAME_LENGTH = 100;

	/**
	 * A new GitSite's name: 1 to {@value #MAX_SITE_NAME_LENGTH} characters, not starting or ending with white space, with
	 * no control character, DEL, or line or paragraph separator.
	 */
	public static final String SITE_NAME_PATTERN = "(?s)^(?!\\s)(?!.*\\s$)[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]{1,100}$";

	/**
	 * A list's search text: up to 200 characters with no control character, DEL, or line or paragraph separator. web
	 * matches it as plain text, case-insensitively, never as a pattern: where it uses SQL {@code LIKE}, it escapes
	 * {@code %}, {@code _} and its escape character first, and binds the text as a parameter.
	 */
	public static final String SEARCH_PATTERN = "(?s)^[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]{1,200}$";

	/**
	 * A list cursor web issued: 1 to 512 characters of base64url, padding allowed. Opaque to every other reader, and
	 * untrusted by web: web decodes it defensively, and honours it only for the tenant, kind and search it was issued
	 * for ({@code CURSOR_INVALID} otherwise), so a cursor carries no reach of its own.
	 */
	public static final String CURSOR_PATTERN = "^[A-Za-z0-9_=-]{1,512}$";

	/**
	 * A field a refusal names: a request property's name as Console's GraphQL spells it ({@code name}, {@code ref},
	 * {@code path}, {@code indexPath}, ...).
	 */
	public static final String FIELD_PATTERN = "^[a-z][A-Za-z]{0,39}$";

	private static final Pattern SHA = Pattern.compile(SHA_PATTERN);

	private static final Pattern REF = Pattern.compile(REF_PATTERN);

	private static final Pattern BRANCH = Pattern.compile(BRANCH_PATTERN);

	private static final Pattern NEW_BRANCH = Pattern.compile(NEW_BRANCH_PATTERN);

	private static final Pattern PATH = Pattern.compile(PATH_PATTERN);

	private static final Pattern SITE_HOST = Pattern.compile(SITE_HOST_PATTERN);

	private static final Pattern GENERAL_NAME = Pattern.compile(GENERAL_NAME_PATTERN);

	private static final Pattern FORGE_NAME = Pattern.compile(FORGE_NAME_PATTERN);

	private static final Pattern SITE_ID = Pattern.compile(SITE_ID_PATTERN);

	private static final Pattern SITE_NAME = Pattern.compile(SITE_NAME_PATTERN);

	private static final Pattern CLONE_URL = Pattern.compile(CLONE_URL_PATTERN);

	private HarnessRepositoryRules() {
	}

	/**
	 * Whether {@code value} is a full git object id.
	 *
	 * @param value the text, or null
	 * @return whether it is 40 lowercase hex digits
	 */
	public static boolean isSha(@Nullable String value) {
		return value != null && SHA.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a ref web will name to the forge.
	 *
	 * @param value the text, or null
	 * @return whether it is a branch, tag or sha by {@link #REF_PATTERN}
	 */
	public static boolean isRef(@Nullable String value) {
		return value != null && REF.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a branch or tag name git accepts, for a write to set or deploy.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #BRANCH_PATTERN}
	 */
	public static boolean isBranch(@Nullable String value) {
		return value != null && BRANCH.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a branch a create may make.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #NEW_BRANCH_PATTERN}
	 */
	public static boolean isNewBranch(@Nullable String value) {
		return value != null && NEW_BRANCH.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a host a new site may be bound to.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #SITE_HOST_PATTERN}
	 */
	public static boolean isSiteHost(@Nullable String value) {
		return value != null && SITE_HOST.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a path inside a repository.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #PATH_PATTERN}
	 */
	public static boolean isPath(@Nullable String value) {
		return value != null && PATH.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a general repository's name.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #GENERAL_NAME_PATTERN}
	 */
	public static boolean isGeneralName(@Nullable String value) {
		return value != null && GENERAL_NAME.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a forge-safe repository name.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #FORGE_NAME_PATTERN}
	 */
	public static boolean isForgeName(@Nullable String value) {
		return value != null && FORGE_NAME.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a GitSite id as this wire names one.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #SITE_ID_PATTERN}
	 */
	public static boolean isSiteId(@Nullable String value) {
		return value != null && SITE_ID.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a new GitSite's name.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #SITE_NAME_PATTERN}
	 */
	public static boolean isSiteName(@Nullable String value) {
		return value != null && SITE_NAME.matcher(value).matches();
	}

	/**
	 * Whether {@code value} is a clone URL an answer may carry.
	 *
	 * @param value the text, or null
	 * @return whether it passes {@link #CLONE_URL_PATTERN}
	 */
	public static boolean isCloneUrl(@Nullable String value) {
		return value != null && CLONE_URL.matcher(value).matches();
	}
}
