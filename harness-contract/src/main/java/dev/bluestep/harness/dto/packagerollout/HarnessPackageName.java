package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;
import java.util.regex.Pattern;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * A marketplace package's repository name as a rollout names it: the marketplace's own repository-name rule, with no
 * required prefix (a package promoted from a script is {@code b6p-}, but a package pushed by hand is named as its
 * author likes). It mirrors the gateway's rule ({@code GitTarget.Marketplace.isValidName}, plus the names the forge
 * reserves): lowercase letters, digits, {@code .}, {@code _}, {@code -}; starts and ends alphanumeric; at most
 * {@value #MAX_LENGTH} characters; no {@code ..}; no reserved suffix ({@code .git}, {@code .wiki}, {@code .rss},
 * {@code .atom}). A bare string on the wire. Promotion's own name stays
 * {@link dev.bluestep.harness.dto.packagepromotion.HarnessRepoName}.
 *
 * @param value the repository name
 */
public record HarnessPackageName(
		@jakarta.validation.constraints.Pattern(regexp = HarnessPackageName.PATTERN) @JsonValue String value) {

	/** The longest name the gateway takes. */
	public static final int MAX_LENGTH = 100;

	/** The whole rule as a regular expression. */
	public static final String PATTERN = "^(?!.*\\.\\.)(?!.*\\.(?:git|wiki|rss|atom)$)[a-z0-9](?:[a-z0-9._-]{0,98}[a-z0-9])?$";

	private static final Pattern COMPILED = Pattern.compile(PATTERN, 0);

	/** Requires the marketplace's rule. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessPackageName {
		Objects.requireNonNull(value, "value");
		if (!COMPILED.matcher(value).matches()) {
			throw new IllegalArgumentException("not a marketplace package name");
		}
	}
}
