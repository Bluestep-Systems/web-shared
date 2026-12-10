package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Pattern;

/**
 * The gateway's id of the push a rollout belongs to (its pending id). Opaque to web, which only logs it and writes it
 * in the schema history commit message, so a set's history says which push moved it. Letters, digits, {@code .},
 * {@code _} and {@code -}, 1 to {@value #MAX_LENGTH} characters, so it is safe in a log line and a commit message. A
 * bare string on the wire.
 *
 * @param value the id
 */
public record HarnessRolloutId(@Pattern(regexp = HarnessRolloutId.PATTERN) @JsonValue String value) {

	/** The longest id taken. */
	public static final int MAX_LENGTH = 64;

	/** What an id may be. */
	public static final String PATTERN = "^[A-Za-z0-9._-]{1,64}$";

	/** Requires the pattern. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessRolloutId {
		Objects.requireNonNull(value, "value");
		if (!value.matches(PATTERN)) {
			throw new IllegalArgumentException("not a rollout id");
		}
	}
}
