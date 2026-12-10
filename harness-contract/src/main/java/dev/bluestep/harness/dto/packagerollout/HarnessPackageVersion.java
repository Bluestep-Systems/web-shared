package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Pattern;

/**
 * A package's semantic version, {@code major.minor.patch} with an optional pre-release and build part, no leading
 * {@code v} (a tag adds it: {@link HarnessPackageTag}). A bare string on the wire.
 *
 * @param value the version
 */
public record HarnessPackageVersion(@Pattern(regexp = HarnessPackageVersion.PATTERN) @JsonValue String value) {

	/** Semantic versioning's grammar, without the {@code v}. */
	public static final String PATTERN = "^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)"
		+ "(?:-(?:0|[1-9][0-9]*|[0-9]*[A-Za-z-][0-9A-Za-z-]*)(?:\\.(?:0|[1-9][0-9]*|[0-9]*[A-Za-z-][0-9A-Za-z-]*))*)?(?:\\+[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?$";

	/** Requires a semantic version. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessPackageVersion {
		Objects.requireNonNull(value, "value");
		if (!value.matches(PATTERN)) {
			throw new IllegalArgumentException("not a semantic version");
		}
	}
}
