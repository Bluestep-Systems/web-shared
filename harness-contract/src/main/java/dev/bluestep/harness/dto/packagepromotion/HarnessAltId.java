package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.NotBlank;

/**
 * An object's altId (FID), the stable identity a package refers to it by (R-82). A bare string on the wire.
 *
 * @param value the altId as web stores it, never blank
 */
public record HarnessAltId(@NotBlank @JsonValue String value) {

	/** Requires a non-blank value. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessAltId {
		Objects.requireNonNull(value, "value");
		if (value.isBlank()) {
			throw new IllegalArgumentException("altId is blank");
		}
	}
}
