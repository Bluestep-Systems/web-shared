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
 * web's answer to {@code POST .../deploy-gitsite}. {@code 200} for a valid id and a body that binds and validates,
 * whatever came of the write; {@code 400} otherwise; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: {@code CHANGED} (the site now deploys from the repository at the ref; web has started its
 * deploy) and {@code UNCHANGED} (it already did, at that ref and index) carry the site and no refusal; {@code REFUSED}
 * carries one refusal and no site; the absent states ({@code NOT_FOUND}: no such general repository, or no such GitSite
 * in this tenant) carry nothing.</p>
 *
 * <p>{@code REFUSED} means nothing was written, except {@code FORGE_UNAVAILABLE} (outcome unknown; re-read). A new
 * site in a tenant with no primary administrator is {@code REFUSED} with {@code NO_TENANT_ADMINISTRATOR} (1.9.0); a
 * reader on an earlier contract binds that code as {@code UNKNOWN}.</p>
 *
 * @param tenant  the tenant asked about, {@code U<number>}
 * @param state   what came of the write; UNKNOWN only as a reader's binding of a newer one
 * @param site    one element with {@code CHANGED} or {@code UNCHANGED}, the site
 * @param refusal one element with {@code REFUSED}, why
 */
public record HarnessDeployGitSiteOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryWriteState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessGitSiteRef> site,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepositoryRefusal> refusal) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessDeployGitSiteOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		site = List.copyOf(Objects.requireNonNull(site, "site"));
		refusal = List.copyOf(Objects.requireNonNull(refusal, "refusal"));
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the outcome's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case CHANGED, UNCHANGED -> site.size() == 1 && refusal.isEmpty();
			case REFUSED -> refusal.size() == 1 && site.isEmpty();
			case TENANT_ABSENT, NOT_FOUND -> site.isEmpty() && refusal.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
