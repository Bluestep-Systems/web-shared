package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * One preflight check and its verdict (1.3.0).
 *
 * @param code       the check; UNKNOWN only as a reader's binding of a newer one
 * @param verdict    its verdict; UNKNOWN only as a reader's binding of a newer one
 * @param message    the verdict as one line of plain text for a fleet super ({@link HarnessProvisioningRefusal#SENTENCE})
 * @param files      {@code LARGE_FILES} only: the largest files the copy carries across databases, largest first, at
 *                   most {@value #MAX_FILES}, each a file's name as plain text; empty for every other check
 * @param filesTotal {@code LARGE_FILES} only: how many such files there are in all, at least {@code files}' size; 0 for
 *                   every other check
 */
public record HarnessPreflightCheck(
		@NotNull HarnessPreflightCheckCode code,
		@NotNull HarnessCheckVerdict verdict,
		@NotNull @Size(max = HarnessProvisioningRefusal.MAX_MESSAGE) @Pattern(regexp = HarnessProvisioningRefusal.SENTENCE) String message,
		@NotNull @Size(max = MAX_FILES) List<@NotNull @Size(max = MAX_FILE_NAME) @Pattern(regexp = HarnessProvisioningRefusal.SENTENCE) String> files,
		@PositiveOrZero int filesTotal) {

	/** The most files {@code LARGE_FILES} lists. */
	public static final int MAX_FILES = 50;

	/** The longest file name listed. */
	public static final int MAX_FILE_NAME = 500;

	/** Requires every component, and copies the list. */
	public HarnessPreflightCheck {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(verdict, "verdict");
		Objects.requireNonNull(message, "message");
		files = List.copyOf(files);
	}

	/**
	 * Whether the file list belongs to this check and agrees with its total.
	 *
	 * @return whether it does
	 */
	@JsonIgnore
	@AssertTrue(message = "only LARGE_FILES lists files, and never more than its total")
	public boolean isFileListConsistent() {
		return switch (code) {
			case LARGE_FILES -> files.size() <= filesTotal;
			case UNKNOWN -> true;
			default -> files.isEmpty() && filesTotal == 0;
		};
	}
}
