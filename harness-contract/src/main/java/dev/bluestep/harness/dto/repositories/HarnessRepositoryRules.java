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

	/** The longest path the wire takes, in characters. */
	public static final int MAX_PATH_LENGTH = 4096;

	/**
	 * A path inside a repository: relative (no leading {@code /}), no empty segment ({@code //} or a trailing
	 * {@code /}), no {@code .} or {@code ..} segment, and no NUL, C0 or C1 control character, DEL, or line or paragraph
	 * separator; 1 to {@value #MAX_PATH_LENGTH} characters. Git itself never stores a path this refuses.
	 */
	public static final String PATH_PATTERN = "(?s)^(?!/)(?!.*//)(?!.*/$)(?!(?:.*/)?\\.{1,2}(?:/|$))"
		+ "[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]{1,4096}$";

	/**
	 * A general repository's name (web's {@code GitRoute.General.isValidName}): lowercase letters, digits, {@code .},
	 * {@code _}, {@code -}; starts and ends with a letter or digit; at most 100 characters; never script-shaped
	 * ({@code <digits>___<digits>}) and never ending in {@code .git}.
	 */
	public static final String GENERAL_NAME_PATTERN = "(?s)^(?!.*\\.git$)(?![0-9]+___[0-9]+$)[a-z0-9](?:[a-z0-9._-]{0,98}[a-z0-9])?$";

	/**
	 * Any repository's name as the forge holds it (web's {@code ForgeRepo} baseline): one segment of 1 to 100 letters,
	 * digits, {@code .}, {@code _} or {@code -}, never {@code .} or {@code ..}, never ending in {@code .git}. A name that
	 * passes is one path segment and cannot address a resource outside its org.
	 */
	public static final String FORGE_NAME_PATTERN = "(?s)^(?!\\.{1,2}$)(?!.*\\.git$)[A-Za-z0-9._-]{1,100}$";

	/** The separator between a repository id's kind and its name; never a forge name character. */
	public static final char ID_SEPARATOR = ':';

	/**
	 * A repository id ({@link HarnessRepositoryId}): a kind's wire name (upper-case letters and {@code _}, so a newer
	 * web's kind still binds), {@value #ID_SEPARATOR}, and a name by {@link #FORGE_NAME_PATTERN}.
	 */
	public static final String ID_PATTERN = "(?s)^[A-Z][A-Z_]{0,39}:(?!\\.{1,2}$)(?!.*\\.git$)[A-Za-z0-9._-]{1,100}$";

	/**
	 * A GitSite's id as this wire names it: web's key text of the site, {@code <classid>___<seqnum>}, schema-free; web
	 * resolves it in the path's tenant only.
	 */
	public static final String SITE_ID_PATTERN = "^[1-9][0-9]{0,9}___[1-9][0-9]{0,18}$";

	/** The longest name a new GitSite takes. */
	public static final int MAX_SITE_NAME_LENGTH = 100;

	/**
	 * A new GitSite's name: 1 to {@value #MAX_SITE_NAME_LENGTH} characters, not starting or ending with white space, with
	 * no control character, DEL, or line or paragraph separator.
	 */
	public static final String SITE_NAME_PATTERN = "(?s)^(?!\\s)(?!.*\\s$)[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]{1,100}$";

	/**
	 * A list's search text: up to 200 characters with no control character, DEL, or line or paragraph separator. web
	 * matches it as plain text, case-insensitively, never as a pattern.
	 */
	public static final String SEARCH_PATTERN = "(?s)^[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]{1,200}$";

	/** A list cursor web issued: 1 to 512 characters of base64url, padding allowed. Opaque to every other reader. */
	public static final String CURSOR_PATTERN = "^[A-Za-z0-9_=-]{1,512}$";

	/**
	 * A field a refusal names: a request property's name as Console's GraphQL spells it ({@code name}, {@code ref},
	 * {@code path}, {@code indexPath}, ...).
	 */
	public static final String FIELD_PATTERN = "^[a-z][A-Za-z]{0,39}$";

	private static final Pattern SHA = Pattern.compile(SHA_PATTERN);

	private static final Pattern REF = Pattern.compile(REF_PATTERN);

	private static final Pattern PATH = Pattern.compile(PATH_PATTERN);

	private static final Pattern GENERAL_NAME = Pattern.compile(GENERAL_NAME_PATTERN);

	private static final Pattern FORGE_NAME = Pattern.compile(FORGE_NAME_PATTERN);

	private static final Pattern SITE_ID = Pattern.compile(SITE_ID_PATTERN);

	private static final Pattern SITE_NAME = Pattern.compile(SITE_NAME_PATTERN);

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
}
