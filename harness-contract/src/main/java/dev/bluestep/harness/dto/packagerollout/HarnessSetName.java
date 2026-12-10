package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The name of a tenant's manifest set: the unit one apply writes and one lock belongs to. Opaque to the wire; a bare
 * string on it. Not blank, at most {@value #MAX_LENGTH} characters, no control characters.
 *
 * @param value the set's name as the tenant records it
 */
public record HarnessSetName(@NotBlank @Size(max = HarnessSetName.MAX_LENGTH) @JsonValue String value) {

	/** The longest set name taken. */
	public static final int MAX_LENGTH = 200;

	/** Requires a non-blank value within the limit and with no control character. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessSetName {
		Objects.requireNonNull(value, "value");
		if (value.isBlank()) {
			throw new IllegalArgumentException("set name is blank");
		}
		if (value.length() > MAX_LENGTH) {
			throw new IllegalArgumentException("set name is longer than " + MAX_LENGTH);
		}
		if (value.codePoints().anyMatch(Character::isISOControl)) {
			throw new IllegalArgumentException("set name has a control character");
		}
	}
}
