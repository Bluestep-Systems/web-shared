package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * An object's altId (FID), the stable identity a package refers to it by (R-82). A bare string on the wire. It is
 * opaque and unchanged on the wire; the repository name proposed from it is
 * {@link HarnessRepoName#proposedFor(HarnessAltId)}'s normalization of it (R-91).
 *
 * <p>Held to web's storage (a {@code varchar(500)} column) and to no control characters (R-91).</p>
 *
 * @param value the altId as web stores it: not blank, at most {@value #MAX_LENGTH} characters, no control characters
 */
public record HarnessAltId(@NotBlank @Size(max = HarnessAltId.MAX_LENGTH) @JsonValue String value) {

	/** The longest altId web stores. */
	public static final int MAX_LENGTH = 500;

	/** Requires a non-blank value within the limit and with no control character. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessAltId {
		Objects.requireNonNull(value, "value");
		if (value.isBlank()) {
			throw new IllegalArgumentException("altId is blank");
		}
		if (value.length() > MAX_LENGTH) {
			throw new IllegalArgumentException("altId is longer than " + MAX_LENGTH);
		}
		if (value.codePoints().anyMatch(Character::isISOControl)) {
			throw new IllegalArgumentException("altId has a control character");
		}
	}
}
