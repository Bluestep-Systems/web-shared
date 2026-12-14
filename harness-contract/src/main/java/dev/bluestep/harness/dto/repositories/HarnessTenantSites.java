package dev.bluestep.harness.dto.repositories;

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
 * web's answer to {@code GET /harness/repositories/{tenantId}/sites} (1.8.0): the tenant's sites of every kind, trashed
 * sites excluded, for a Console picker. {@code 200} for a valid id, whatever web found; {@code 400} for an id that is not
 * {@code U<number>}; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: {@code FOUND} carries the sites (none, for a tenant with none); every other state carries
 * none. States sent: {@code FOUND}, {@code TENANT_ABSENT}.</p>
 *
 * @param tenant the tenant asked about, {@code U<number>}
 * @param state  what web found; UNKNOWN only as a reader's binding of a newer one
 * @param sites  the tenant's sites
 */
public record HarnessTenantSites(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryReadState state,
		@NotNull @Size(max = MAX_SITES) List<@Valid @NotNull HarnessSiteRef> sites) {

	/** The most sites one answer carries. */
	public static final int MAX_SITES = 10_000;

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessTenantSites {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		sites = List.copyOf(Objects.requireNonNull(sites, "sites"));
	}

	/**
	 * An answer with no sites, for a state that carries none.
	 *
	 * @param tenant the tenant asked about
	 * @param state  the state
	 * @return the answer
	 */
	public static HarnessTenantSites without(String tenant, HarnessRepositoryReadState state) {
		return new HarnessTenantSites(tenant, state, List.of());
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the sites must agree with the state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FOUND, UNKNOWN -> true;
			case TENANT_ABSENT, NOT_FOUND, FORGE_UNAVAILABLE, CURSOR_INVALID -> sites.isEmpty();
		};
	}
}
