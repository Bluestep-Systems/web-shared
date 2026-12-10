package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import jakarta.validation.constraints.Pattern;

/**
 * The digest of a tested plan in its canonical form: SHA-256, 64 lowercase hex digits. It names the plan a verdict is
 * about, so a gateway can tell that the plan it tested is not another. A bare string on the wire.
 *
 * @param value the digest
 */
public record HarnessPlanDigest(@Pattern(regexp = HarnessPlanDigest.PATTERN) @JsonValue String value) {

	/** What a digest is: 64 lowercase hex digits. */
	public static final String PATTERN = "^[0-9a-f]{64}$";

	/** Requires 64 lowercase hex digits. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessPlanDigest {
		Objects.requireNonNull(value, "value");
		if (!value.matches(PATTERN)) {
			throw new IllegalArgumentException("not a plan digest");
		}
	}
}
