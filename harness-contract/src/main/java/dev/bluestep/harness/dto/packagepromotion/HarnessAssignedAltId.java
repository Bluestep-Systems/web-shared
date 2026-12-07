package dev.bluestep.harness.dto.packagepromotion;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * An altId assigned to an object that lacked one.
 *
 * @param object the object
 * @param altId  the altId now stored on it
 */
public record HarnessAssignedAltId(@NotNull @Valid HarnessObjectRef object, @NotNull @Valid HarnessAltId altId) {

	/** Requires both. */
	public HarnessAssignedAltId {
		Objects.requireNonNull(object, "object");
		Objects.requireNonNull(altId, "altId");
	}
}
