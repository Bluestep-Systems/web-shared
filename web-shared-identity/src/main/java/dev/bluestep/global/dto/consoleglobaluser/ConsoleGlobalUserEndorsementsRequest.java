package dev.bluestep.global.dto.consoleglobaluser;

import java.text.Normalizer;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.endorsement.PlatformEndorsement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The Console's change to one global user's platform endorsements (from 6.20.0): the body of
 * {@code PUT /console-global-users/{classid}/{seqnum}/endorsements}. The acting true-super rides in
 * {@code B6P-Acting-Global-User} ({@code MyAccountHeaders.ACTING_GLOBAL_USER_HEADER}) and their step-up ticket in
 * {@code B6P-Step-Up-Ticket} ({@code StepUpHeaders.STEP_UP_TICKET_HEADER}), never in the body.
 *
 * <p>Only the endorsements: this is not the whole-record write, and nothing here can reach the account's credential,
 * super flag, reseller, e-mail, username or linked sign-ins. Nor the stored ciphertext: web-global reads and writes it
 * itself.</p>
 *
 * <p><b>Catalog ids, kept tokens, and (from 6.52.0) custom tokens.</b> {@code endorsements} names catalog ids only
 * ({@code PlatformEndorsement} ids, matched exactly; any other is refused
 * {@link ConsoleGlobalUserWriteRefusal.Reason#UNKNOWN_ENDORSEMENT}). {@code keepUnrecognized} keeps or drops tokens the
 * account already holds (any other is refused {@link ConsoleGlobalUserWriteRefusal.Reason#KEEP_NOT_STORED}).
 * {@code addUnrecognized} (6.52.0, CU-1k5g91bvrw4) is the one free-text input: custom tokens the account is to hold
 * afterwards, each held to {@link #customTokenRefusal}. Only an acting account holding ENDORSE may send a non-empty
 * one; a grant right never covers a custom token
 * ({@link ConsoleGlobalUserWriteRefusal.Reason#ENDORSE_REQUIRED}).</p>
 *
 * <p><b>A token added and dropped at once is refused.</b> The tokens held afterwards are those of
 * {@code keepUnrecognized} (or every stored one, when it is absent) together with every one of
 * {@code addUnrecognized}. A token the account already holds, named in {@code addUnrecognized} and left out of an
 * explicit {@code keepUnrecognized} list, asks for it to be both kept and dropped: the write is refused
 * {@link ConsoleGlobalUserWriteRefusal.Reason#CONTRADICTORY_ENDORSEMENTS} and nothing changes (ruling 2026-12-15).
 * Otherwise adding a token the account already holds changes nothing for that token. A token exactly equal to a
 * catalog id is never a custom token
 * ({@link ConsoleGlobalUserWriteRefusal.Reason#CUSTOM_ENDORSEMENT_IS_CATALOG}).</p>
 *
 * @param expectedVersion  the {@link ConsoleGlobalUser#version} the Console read the account at, unchanged; a write
 *                         against any other version is refused
 *                         ({@link ConsoleGlobalUserWriteRefusal.Reason#VERSION_MISMATCH})
 * @param endorsements     the complete set of catalog ids the account is to hold afterwards: every one not listed is
 *                         removed. Order carries no meaning and a repeat is tolerated. Required (an empty list holds
 *                         none)
 * @param keepUnrecognized which of the account's unrecognized tokens ({@link ConsoleEndorsements#unrecognized()}) to
 *                         keep: absent (null, or left off the wire) keeps every one now stored; a list keeps exactly
 *                         those, each of which must be stored now (an empty one keeps none). Order carries no meaning
 *                         and a repeat is tolerated
 * @param addUnrecognized  (6.52.0) custom tokens to add, each held to {@link #customTokenRefusal}: absent (null, or
 *                         left off the wire) or empty adds none, and an empty list is left off the wire, so a request
 *                         that adds nothing reads exactly as it did before 6.52.0. Order carries no meaning and a
 *                         repeat is tolerated. A web-global before 6.52.0 ignores the member, so a sender sends a
 *                         non-empty one only to a web-global that negotiates 6.52.0
 */
public record ConsoleGlobalUserEndorsementsRequest(
		@NotBlank @Size(max = ConsoleGlobalUserDisabledRequest.MAX_VERSION) String expectedVersion,
		@Size(max = MAX_ENDORSEMENTS) List<String> endorsements,
		@Size(max = MAX_KEPT) @Nullable List<String> keepUnrecognized,
		@JsonInclude(JsonInclude.Include.NON_EMPTY) @Size(max = MAX_ADDED) List<String> addUnrecognized) {

	/** The most ids {@link #endorsements} may list, repeats included: the catalog several times over. */
	public static final int MAX_ENDORSEMENTS = 100;

	/**
	 * The most tokens {@link #keepUnrecognized} may list, repeats included: what the stored text can hold (2991 UTF-8
	 * bytes, at least two per token with its separator) with room to spare.
	 */
	public static final int MAX_KEPT = 1500;

	/**
	 * The most tokens {@link #addUnrecognized} may list, repeats included (6.52.0). A person adds a few at a time; the
	 * stored text's 2991 bytes still bound what the account can hold
	 * ({@link ConsoleGlobalUserWriteRefusal.Reason#TOO_LONG}).
	 */
	public static final int MAX_ADDED = 100;

	/** The most Unicode code points one custom token may have (6.52.0). */
	public static final int MAX_TOKEN_LENGTH = 50;

	/** The ASCII whitespace the monolith splits the stored text on ({@code \s}: space, tab, LF, VT, FF, CR). */
	private static final String ASCII_WHITESPACE = " \t\n\u000B\f\r";

	/**
	 * Code points that render as nothing, inclusive ranges: Unicode's Default_Ignorable_Code_Point set as
	 * DerivedCoreProperties.txt lists it for Unicode 15.1.0 (Java has no property for it; the set is unchanged in
	 * 16.0.0), which includes the Hangul fillers U+115F, U+1160, U+3164 and U+FFA0 and the variation selectors; and
	 * U+2800 BRAILLE PATTERN BLANK, which is not default-ignorable but draws as a blank. Many are also format
	 * characters, refused by type as well.
	 */
	private static final int[][] INVISIBLE = {
		{0x00AD, 0x00AD}, {0x034F, 0x034F}, {0x061C, 0x061C}, {0x115F, 0x1160}, {0x17B4, 0x17B5}, {0x180B, 0x180F},
		{0x200B, 0x200F}, {0x202A, 0x202E}, {0x2060, 0x206F}, {0x2800, 0x2800}, {0x3164, 0x3164}, {0xFE00, 0xFE0F},
		{0xFEFF, 0xFEFF}, {0xFFA0, 0xFFA0}, {0xFFF0, 0xFFF8}, {0x1BCA0, 0x1BCA3}, {0x1D173, 0x1D17A},
		{0xE0000, 0xE0FFF}};

	/**
	 * Requires the version and the list (an omitted one binds to null whatever the null-marking says), reads an
	 * omitted {@code addUnrecognized} as none, and refuses a null entry in any list.
	 */
	public ConsoleGlobalUserEndorsementsRequest {
		Objects.requireNonNull(expectedVersion, "expectedVersion");
		Objects.requireNonNull(endorsements, "endorsements");
		endorsements = List.copyOf(endorsements);
		keepUnrecognized = keepUnrecognized == null ? null : List.copyOf(keepUnrecognized);
		addUnrecognized = addUnrecognized == null ? List.of() : List.copyOf(addUnrecognized);
	}

	/** A change that adds no custom token: the shape before 6.52.0. */
	public ConsoleGlobalUserEndorsementsRequest(String expectedVersion, List<String> endorsements,
			@Nullable List<String> keepUnrecognized) {
		this(expectedVersion, endorsements, keepUnrecognized, List.of());
	}

	/** A change that keeps every unrecognized token now stored and adds none. */
	public ConsoleGlobalUserEndorsementsRequest(String expectedVersion, List<String> endorsements) {
		this(expectedVersion, endorsements, null, List.of());
	}

	/** {@link #keepUnrecognized}, as an {@code Optional}: empty keeps every unrecognized token now stored. */
	public Optional<List<String>> optKeepUnrecognized() {
		return Optional.ofNullable(keepUnrecognized);
	}

	/**
	 * Why {@code token} cannot be added as a custom endorsement (6.52.0), or empty when it can. The one rule web-global
	 * and the gateway both hold an added token to:
	 *
	 * <ul>
	 *   <li>{@link ConsoleGlobalUserWriteRefusal.Reason#INVALID_CUSTOM_ENDORSEMENT}: not 1 to {@link #MAX_TOKEN_LENGTH}
	 *       code points; holding whitespace or an invisible character: ASCII whitespace (the monolith's {@code \s},
	 *       which would split it into several tokens), any other control character (the stored text may hold none),
	 *       any space separator (a no-break space included), a line or paragraph separator, or a format character
	 *       (zero-width characters, bidirectional controls, U+FEFF, the soft hyphen); any other invisible character: a
	 *       default-ignorable code point (Unicode's Default_Ignorable_Code_Point, the variation selectors and the
	 *       combining grapheme joiner included), a Hangul filler (U+115F, U+1160, U+3164, U+FFA0) or U+2800 BRAILLE
	 *       PATTERN BLANK; a combining mark as its first code point (a lone mark, which NFC leaves as it is); an
	 *       unpaired surrogate (not UTF-8); or not in Unicode normalization form NFC, so two tokens that look alike
	 *       are stored alike (rulings 2026-12-15, "Refuse invisible + NFC" and "Fix before merge"). Look-alikes that
	 *       only NFKC would fold stay allowed. Case variants of catalog ids ({@code engineer}) are allowed.</li>
	 *   <li>{@link ConsoleGlobalUserWriteRefusal.Reason#CUSTOM_ENDORSEMENT_IS_CATALOG}: exactly a catalog id
	 *       ({@link PlatformEndorsement#fromId}), which would read back as that endorsement; it belongs in
	 *       {@link #endorsements}.</li>
	 * </ul>
	 *
	 * <p><b>The catalog is this library's.</b> A web-global built on a web-shared older than the web it serves does not
	 * know an id web catalogued since, so it accepts that id as a custom token, which web then reads as the endorsement
	 * itself. Ship web-global promptly after any catalog addition (ruling 2026-12-15, "Document the window").</p>
	 *
	 * @param token one entry of {@link #addUnrecognized}
	 * @return the refusal reason, or empty for a token that may be added
	 */
	public static Optional<ConsoleGlobalUserWriteRefusal.Reason> customTokenRefusal(String token) {
		if (token.isEmpty() || token.codePointCount(0, token.length()) > MAX_TOKEN_LENGTH
				|| token.codePoints().anyMatch(ConsoleGlobalUserEndorsementsRequest::unusable)
				|| combiningMark(token.codePointAt(0))
				|| !Normalizer.isNormalized(token, Normalizer.Form.NFC)) {
			return Optional.of(ConsoleGlobalUserWriteRefusal.Reason.INVALID_CUSTOM_ENDORSEMENT);
		}
		if (PlatformEndorsement.fromId(token).isPresent()) {
			return Optional.of(ConsoleGlobalUserWriteRefusal.Reason.CUSTOM_ENDORSEMENT_IS_CATALOG);
		}
		return Optional.empty();
	}

	/**
	 * Whitespace or an invisible character: ASCII whitespace, any other control character, a space, line or paragraph
	 * separator, a format character, an unpaired surrogate, or one of {@link #INVISIBLE}.
	 */
	private static boolean unusable(int codePoint) {
		int type = Character.getType(codePoint);
		if (ASCII_WHITESPACE.indexOf(codePoint) >= 0 || type == Character.CONTROL || type == Character.SURROGATE
				|| type == Character.FORMAT || type == Character.SPACE_SEPARATOR || type == Character.LINE_SEPARATOR
				|| type == Character.PARAGRAPH_SEPARATOR) {
			return true;
		}
		for (int[] range : INVISIBLE) {
			if (codePoint >= range[0] && codePoint <= range[1]) {
				return true;
			}
		}
		return false;
	}

	/** A combining mark: nothing to combine with when it leads a token, so it draws as nothing or on what precedes. */
	private static boolean combiningMark(int codePoint) {
		int type = Character.getType(codePoint);
		return type == Character.NON_SPACING_MARK || type == Character.ENCLOSING_MARK
				|| type == Character.COMBINING_SPACING_MARK;
	}
}
