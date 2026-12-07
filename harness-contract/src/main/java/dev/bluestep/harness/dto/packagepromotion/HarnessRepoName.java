package dev.bluestep.harness.dto.packagepromotion;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * A marketplace repository's name: {@code b6p-} and a suffix (R-82, R-83). It mirrors the gateway's rule
 * ({@code GitTarget.Marketplace.isValidName} and {@code JsonRegistryRepoRequestReader.isForgeReserved}, so a name
 * that passes here is not refused at adoption): lowercase letters, digits, {@code .}, {@code _}, {@code -}; starts
 * and ends alphanumeric; at most {@value #MAX_LENGTH} characters; no {@code ..}; no reserved suffix
 * ({@code .git}, {@code .wiki}, {@code .rss}, {@code .atom}). A bare string on the wire.
 *
 * @param value the full name, prefix included
 */
public record HarnessRepoName(
		@jakarta.validation.constraints.Pattern(regexp = HarnessRepoName.PATTERN) @JsonValue String value) {

	/** The prefix every promoted package's repository carries (R-83). */
	public static final String PREFIX = "b6p-";

	/** The longest name the gateway takes. */
	public static final int MAX_LENGTH = 100;

	/** The whole rule as a regular expression. */
	public static final String PATTERN = "^(?!.*\\.\\.)(?!.*\\.(?:git|wiki|rss|atom)$)b6p-[a-z0-9](?:[a-z0-9._-]{0,94}[a-z0-9])?$";

	private static final Pattern COMPILED = Pattern.compile(PATTERN, 0);

	private static final Pattern OTHER_RUN = Pattern.compile("[^a-z0-9]+");

	/** Requires the prefix and the gateway's rule. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessRepoName {
		Objects.requireNonNull(value, "value");
		if (!COMPILED.matcher(value).matches()) {
			throw new IllegalArgumentException("not a marketplace repository name");
		}
	}

	/**
	 * The default name proposed for an altId (R-91): {@code b6p-} and the altId lowercased, each run of characters
	 * other than a-z and 0-9 replaced by one {@code -}, trimmed of leading and trailing {@code -}, and cut so the
	 * whole name is at most {@value #MAX_LENGTH} characters (trimmed again after the cut).
	 * {@code Audit API/v2} gives {@code b6p-audit-api-v2}. The altId itself is unchanged, and the promoter may edit
	 * the proposal. Distinct altIds can normalize alike; the gateway's {@code NAME_TAKEN} is the arbiter.
	 *
	 * @param altId the altId
	 * @return the proposed name
	 * @throws IllegalArgumentException if the altId has no letter or digit a-z, A-Z or 0-9 to build a name from
	 */
	public static HarnessRepoName proposedFor(HarnessAltId altId) {
		String body = OTHER_RUN.matcher(altId.value().toLowerCase(Locale.ROOT)).replaceAll("-");
		body = trimDashes(body);
		if (body.length() > MAX_LENGTH - PREFIX.length()) {
			body = trimDashes(body.substring(0, MAX_LENGTH - PREFIX.length()));
		}
		if (body.isEmpty()) {
			throw new IllegalArgumentException("altId has no letter or digit to name a repository from");
		}
		return new HarnessRepoName(PREFIX + body);
	}

	private static String trimDashes(String text) {
		int start = 0;
		int end = text.length();
		while (start < end && text.charAt(start) == '-') {
			start++;
		}
		while (end > start && text.charAt(end - 1) == '-') {
			end--;
		}
		return text.substring(start, end);
	}
}
