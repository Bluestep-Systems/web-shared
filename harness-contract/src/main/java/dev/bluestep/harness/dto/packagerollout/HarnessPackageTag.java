package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Pattern;

/**
 * A version tag of a package repository: {@code v} and a semantic version. Only such tags mean a version to a consumer;
 * any other tag is ignored. A bare string on the wire.
 *
 * @param value the tag name
 */
public record HarnessPackageTag(@Pattern(regexp = HarnessPackageTag.PATTERN) @JsonValue String value) {

	/** {@code v} and {@link HarnessPackageVersion#PATTERN}'s grammar. */
	public static final String PATTERN = "^v(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)"
		+ "(?:-(?:0|[1-9][0-9]*|[0-9]*[A-Za-z-][0-9A-Za-z-]*)(?:\\.(?:0|[1-9][0-9]*|[0-9]*[A-Za-z-][0-9A-Za-z-]*))*)?(?:\\+[0-9A-Za-z-]+(?:\\.[0-9A-Za-z-]+)*)?$";

	/** Requires {@code v<semver>}. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessPackageTag {
		Objects.requireNonNull(value, "value");
		if (!value.matches(PATTERN)) {
			throw new IllegalArgumentException("not a version tag");
		}
	}

	/**
	 * The version the tag names.
	 *
	 * @return the tag without its {@code v}
	 */
	public HarnessPackageVersion version() {
		return new HarnessPackageVersion(value.substring(1));
	}
}
