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
 * web's answer to {@code GET /harness/tenant-provisioning/usernames?name=<username>[&source=<tenantId>]} (1.3.0):
 * whether the new tenant's bootstrap administrator may have this username. Advisory: the engine checks again before it
 * writes, and fails the job {@code USERNAME_TAKEN} rather than rename.
 *
 * <ul>
 *   <li>With a source (a copy), asked of the source's namespace: web's username rule, then whether an account of the
 *       source has the name, the source's primary administrator excepted: the copy turns that account into the
 *       bootstrap administrator, so its own username is never a collision (as web's engine has always compared). A selective copy carries only some accounts, so {@code TAKEN} may be cautious; it is
 *       never wrongly {@code AVAILABLE}.</li>
 *   <li>Without one (the template, which has no accounts), asked of the destination's namespace: web's rule only.</li>
 * </ul>
 *
 * State and content agree: {@code AVAILABLE} and {@code TAKEN} have no refusals; {@code REFUSED} has refusals
 * ({@code USERNAME_INVALID}, the message stating web's rule; {@code SOURCE_ABSENT}; {@code SOURCE_NOT_HERE}).
 *
 * @param username the username asked about, as asked
 * @param source   at most one element: the source asked against; empty for the template
 * @param state    the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param refusals why the check could not answer, or why the name breaks the rule; empty unless {@code REFUSED}
 */
public record HarnessUsernameCheck(
		@NotNull @Size(max = HarnessBootstrapAdministrator.MAX_USERNAME) String username,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String> source,
		@NotNull HarnessUsernameState state,
		@NotNull List<@Valid @NotNull HarnessProvisioningRefusal> refusals) {

	/** Requires every component, and copies the lists. */
	public HarnessUsernameCheck {
		Objects.requireNonNull(username, "username");
		Objects.requireNonNull(state, "state");
		source = List.copyOf(source);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the username check's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case AVAILABLE, TAKEN -> refusals.isEmpty();
			case REFUSED -> !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
