package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Pattern;

/**
 * A marketplace repository's name, {@code b6p-} and a suffix (R-82, R-83). The proposal is {@code b6p-<altId>}; the
 * promoter edits the part after the prefix. A bare string on the wire.
 *
 * @param value the full name, prefix included
 */
public record HarnessRepoName(@Pattern(regexp = HarnessRepoName.PATTERN) @JsonValue String value) {

	/** What a name is: {@code b6p-} and one or more letters, digits, dots, dashes or underscores. */
	public static final String PATTERN = "^b6p-[A-Za-z0-9][A-Za-z0-9._-]{0,98}$";

	/** Requires the prefix and a legal suffix. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessRepoName {
		Objects.requireNonNull(value, "value");
		if (!value.matches(PATTERN)) {
			throw new IllegalArgumentException("not a marketplace repository name");
		}
	}
}
