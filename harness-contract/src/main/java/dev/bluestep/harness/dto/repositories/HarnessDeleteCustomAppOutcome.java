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
 * web's answer to {@code POST .../delete-custom-app} (1.10.0). {@code 200} for a valid id and a body that binds and
 * validates, whatever came of the delete; {@code 400} otherwise; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: {@code CHANGED} carries the deleted site's id, the hosts released, and whether the
 * repository went too, and no refusal; {@code REFUSED} carries one refusal and nothing else, and nothing was deleted;
 * {@code TENANT_ABSENT} carries nothing. web never answers {@code UNCHANGED} (the delete is not idempotent) nor
 * {@code NOT_FOUND} (an unknown site is a {@code SITE_NOT_FOUND} refusal), so neither validates.</p>
 *
 * <p>{@code REFUSED} always means nothing was deleted, {@code FORGE_UNAVAILABLE} included: web deletes the site only
 * after it has checked, and a forge that fails afterwards is {@code CHANGED} with {@code repositoryDeleted} false.</p>
 *
 * @param tenant            the tenant asked about, {@code U<number>}: the path's tenant, as the request named it
 * @param state             what came of the delete; UNKNOWN only as a reader's binding of a newer one
 * @param siteId            one element with {@code CHANGED}, the deleted site's id, equal to the request's {@code siteId}
 * @param removedHosts      at most 100 distinct hosts, with {@code CHANGED}: every host that was bound to the site and is now released; empty when
 *                          it had none, and with every other state
 * @param repositoryName    at most one element with {@code CHANGED}, the general repository the site deployed from
 *                          (its name, as {@code forge:<name>} names it); empty when it deployed from anything else
 * @param repositoryDeleted whether that repository was deleted too; false with a {@code repositoryName} means the site
 *                          and its domains are gone but the forge could not delete the repository, which is left in
 *                          the list; always false without one, and with every state but {@code CHANGED}
 * @param refusal           one element with {@code REFUSED}, why
 */
public record HarnessDeleteCustomAppOutcome(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryWriteState state,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_ID_PATTERN) String> siteId,
		@NotNull @Size(max = MAX_REMOVED_HOSTS) List<@NotNull @Pattern(regexp = HarnessGitSiteRef.HOST_PATTERN) String> removedHosts,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.GENERAL_NAME_PATTERN) String> repositoryName,
		boolean repositoryDeleted,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessRepositoryRefusal> refusal) {

	/** The most hosts one site's removal reports. */
	public static final int MAX_REMOVED_HOSTS = 100;

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessDeleteCustomAppOutcome {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		siteId = List.copyOf(Objects.requireNonNull(siteId, "siteId"));
		removedHosts = List.copyOf(Objects.requireNonNull(removedHosts, "removedHosts"));
		repositoryName = List.copyOf(Objects.requireNonNull(repositoryName, "repositoryName"));
		refusal = List.copyOf(Objects.requireNonNull(refusal, "refusal"));
	}

	/**
	 * A refused delete: nothing was deleted.
	 *
	 * @param tenant  the tenant asked about
	 * @param refusal why
	 * @return the answer
	 */
	public static HarnessDeleteCustomAppOutcome refused(String tenant, HarnessRepositoryRefusal refusal) {
		return new HarnessDeleteCustomAppOutcome(tenant, HarnessRepositoryWriteState.REFUSED, List.of(), List.of(),
			List.of(), false, List.of(refusal));
	}

	/**
	 * Whether the removed hosts are distinct: a host is released once.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether no host repeats
	 */
	@JsonIgnore
	@AssertTrue(message = "a host is released once")
	public boolean isRemovedHostsDistinct() {
		return removedHosts.stream().distinct().count() == removedHosts.size();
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
		boolean nothing = siteId.isEmpty() && removedHosts.isEmpty() && repositoryName.isEmpty() && !repositoryDeleted;
		return switch (state) {
			case CHANGED -> siteId.size() == 1 && refusal.isEmpty() && (!repositoryDeleted || repositoryName.size() == 1);
			case REFUSED -> refusal.size() == 1 && nothing;
			case TENANT_ABSENT -> refusal.isEmpty() && nothing;
			case UNCHANGED, NOT_FOUND -> false;
			case UNKNOWN -> true;
		};
	}
}
