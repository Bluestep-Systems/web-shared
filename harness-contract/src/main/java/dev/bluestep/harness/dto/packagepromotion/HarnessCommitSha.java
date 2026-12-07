package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Pattern;

/**
 * A git commit id of the origin repository: 40 lowercase hex digits. A bare string on the wire.
 *
 * @param value the full commit sha
 */
public record HarnessCommitSha(@Pattern(regexp = HarnessCommitSha.PATTERN) @JsonValue String value) {

	/** What a commit sha is: 40 lowercase hex digits. */
	public static final String PATTERN = "^[0-9a-f]{40}$";

	/** Requires a full sha. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessCommitSha {
		Objects.requireNonNull(value, "value");
		if (!value.matches(PATTERN)) {
			throw new IllegalArgumentException("not a full commit sha");
		}
	}
}
