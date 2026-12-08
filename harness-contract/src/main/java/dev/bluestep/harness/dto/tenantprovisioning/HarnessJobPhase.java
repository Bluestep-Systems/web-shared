package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Where a job is in its engine's phases (1.3.0). A whole copy and the template have 4 ({@code QUEUED},
 * {@code COPYING_DATABASE}, {@code COPYING_FILES}, {@code FINALIZING}), a selective copy 10; a finalized job stands at
 * {@code total} of {@code total}.
 *
 * @param code  the phase, for a client to branch on: upper-case letters, digits and {@code _} ({@link #CODE_PATTERN});
 *              web names its engine's phases, so a client shows {@link #label} for one it does not know
 * @param label the phase in words for a fleet super, one line of plain text
 * @param index how many phases are done, 0 to {@code total}
 * @param total how many phases this kind of job has
 */
public record HarnessJobPhase(
		@NotNull @Pattern(regexp = CODE_PATTERN) String code,
		@NotNull @Size(max = MAX_LABEL) @Pattern(regexp = HarnessProvisioningRefusal.SENTENCE) String label,
		@PositiveOrZero int index,
		@Positive int total) {

	/** A phase code. */
	public static final String CODE_PATTERN = "^[A-Z][A-Z0-9_]{0,63}$";

	/** The longest label. */
	public static final int MAX_LABEL = 200;

	/** Requires every component. */
	public HarnessJobPhase {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(label, "label");
	}

	/**
	 * Whether the index is within the total.
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a phase's index is at most its total")
	public boolean isIndexWithinTotal() {
		return index <= total;
	}
}
