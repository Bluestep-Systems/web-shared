package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code GET /harness/tenant-provisioning/preflight[?source=<tenantId>]} (1.3.0), asked of the
 * destination's namespace: whether a copy of the source (or, with no source, a tenant from the template) would run
 * there. Writes nothing. web measures within 40 seconds and answers {@code UNMEASURED} past that; the worker's own
 * checks stay binding, since copies in flight change between the two. {@code 200} with {@code Cache-Control: no-store}.
 *
 * <p>Every check is listed once, in {@link HarnessPreflightCheckCode}'s order. For the template only {@code DISK_SPACE}
 * measures anything (against the template's size); the source checks, {@code CROSS_NAMESPACE} and
 * {@code LARGE_FILES} all {@code PASS}. State and content agree: {@code CLEAR} has no {@code FAIL}, {@code BLOCKED} at least
 * one.</p>
 *
 * @param source at most one element: the source asked about, echoed; empty for the template
 * @param state  the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param checks every check, in order
 * @param disk   at most one element: the measurement behind {@code DISK_SPACE}; empty when it was not measured
 */
public record HarnessPreflight(
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String> source,
		@NotNull HarnessPreflightState state,
		@NotNull List<@Valid @NotNull HarnessPreflightCheck> checks,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessDiskSpace> disk) {

	/** Requires every component, and copies the lists. */
	public HarnessPreflight {
		Objects.requireNonNull(state, "state");
		source = List.copyOf(source);
		checks = List.copyOf(checks);
		disk = List.copyOf(disk);
	}

	/**
	 * Whether the state agrees with the verdicts, and no known check is listed twice ({@code UNKNOWN} is held to
	 * nothing).
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the preflight's state must agree with its checks")
	public boolean isContentConsistentWithState() {
		List<HarnessPreflightCheckCode> known = checks.stream().map(HarnessPreflightCheck::code)
			.filter(code -> code != HarnessPreflightCheckCode.UNKNOWN).toList();
		if (known.stream().distinct().count() != known.size()) {
			return false;
		}
		boolean failed = checks.stream().anyMatch(check -> check.verdict() == HarnessCheckVerdict.FAIL);
		return switch (state) {
			case CLEAR -> !failed && !checks.isEmpty();
			case BLOCKED -> failed;
			case UNKNOWN -> true;
		};
	}
}
