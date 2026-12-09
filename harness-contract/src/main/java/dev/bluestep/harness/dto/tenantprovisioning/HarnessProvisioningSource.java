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
 * web's answer to {@code GET /harness/tenant-provisioning/sources/{tenantId}} (1.3.0), asked of the source's own
 * namespace: what a copy of the tenant would start from. Reads its own database only. {@code 200} with
 * {@code Cache-Control: no-store} for a valid id. State and content agree: {@code FOUND} has the profile and no
 * refusals; {@code REFUSED} has no profile, no units and refusals ({@code SOURCE_ABSENT}, {@code SOURCE_NOT_HERE}).
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    the verdict; UNKNOWN only as a reader's binding of a newer one
 * @param profile  one element: the source's profile, which a copy's form starts from; empty unless {@code FOUND}
 * @param units    the source's units, parents before their children; empty unless {@code FOUND} (a tenant with no
 *                 unit has none either)
 * @param refusals why the source cannot be read here; empty unless {@code REFUSED}
 */
public record HarnessProvisioningSource(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessSourceState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessTenantProfile> profile,
		@NotNull List<@Valid @NotNull HarnessSourceUnit> units,
		@NotNull List<@Valid @NotNull HarnessProvisioningRefusal> refusals) {

	/** Requires every component, and copies the lists. */
	public HarnessProvisioningSource {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		profile = List.copyOf(profile);
		units = List.copyOf(units);
		refusals = List.copyOf(refusals);
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the source's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FOUND -> profile.size() == 1 && refusals.isEmpty()
				&& units.stream().map(HarnessSourceUnit::seqnum).distinct().count() == units.size();
			case REFUSED -> profile.isEmpty() && units.isEmpty() && !refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
