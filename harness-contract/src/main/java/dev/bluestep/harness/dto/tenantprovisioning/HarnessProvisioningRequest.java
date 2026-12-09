package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/tenant-provisioning/jobs} (1.3.0), sent to the destination's namespace: queue a
 * tenant built from the template, or a whole or selective copy of a source. web writes its own namespace on the job, so
 * its own task-web runs it; a copy pulls from the source's database as before, with no call to the source's web.
 *
 * <p>Before it writes, web checks the body, the source and its units, the reseller, the domain (suffix allowed, prefix
 * not reserved, host not in use, failing closed), the username in the source, the source's database and schema
 * versions, and the reserved tenant key. Disk space is not measured again (the preflight did, and the worker enforces
 * it). Idempotent on {@link #requestId}: see {@link HarnessSubmitState}.</p>
 *
 * <p>No password: see {@link HarnessBootstrapAdministrator}. The kind and its source agree
 * ({@link #isKindConsistentWithSource()}): {@code TEMPLATE} has no source, units or repositories; {@code WHOLE_COPY}
 * a source and no units or repositories; {@code SELECTIVE_COPY} a source and at least one unit.</p>
 *
 * @param requestId              web-global's request id, a lowercase UUID; web makes it the job's id
 * @param kind                   what to make; never UNKNOWN in a request
 * @param actingUser             the fleet super who asked, for web's audit; not resolved to an account (the tenant does
 *                               not exist yet), and the job runs as a server subject over the new tenant
 * @param actingUserName         that fleet super's name, for the "created by" line of web's support mail
 * @param tenant                 the new tenant's id, {@code U<number>}: the key web-global reserved
 * @param source                 at most one element: the tenant copied from; empty for {@code TEMPLATE}
 * @param unitSeqnums            {@code SELECTIVE_COPY} only: the source's units to keep, distinct, at most
 *                               {@value #MAX_UNITS}; empty for every other kind
 * @param generalRepos           {@code SELECTIVE_COPY} only: general forge repositories to fork as well, by name,
 *                               distinct; empty for every other kind
 * @param profile                the new tenant's profile, complete ({@link HarnessTenantProfile#isComplete()})
 * @param domain                 the new tenant's site host
 * @param bootstrapAdministrator the locked primary administrator's username
 */
public record HarnessProvisioningRequest(
		@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String requestId,
		@NotNull HarnessProvisioningKind kind,
		@NotNull @Valid HarnessActingUser actingUser,
		@NotNull @Size(max = MAX_ACTING_USER_NAME) String actingUserName,
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String> source,
		@NotNull @Size(max = MAX_UNITS) List<@NotNull @Positive Long> unitSeqnums,
		@NotNull @Size(max = MAX_GENERAL_REPOS) List<@NotBlank @Size(max = MAX_REPO_NAME) String> generalRepos,
		@NotNull @Valid HarnessTenantProfile profile,
		@NotNull @Valid HarnessTenantDomain domain,
		@NotNull @Valid HarnessBootstrapAdministrator bootstrapAdministrator) {

	/** The most units a selective copy names. */
	public static final int MAX_UNITS = 1000;

	/** The most general repositories a selective copy names. */
	public static final int MAX_GENERAL_REPOS = 100;

	/** The longest general repository name. */
	public static final int MAX_REPO_NAME = 200;

	/** The longest acting user's name. */
	public static final int MAX_ACTING_USER_NAME = 200;

	/** Requires every component, and copies the lists. */
	public HarnessProvisioningRequest {
		Objects.requireNonNull(requestId, "requestId");
		Objects.requireNonNull(kind, "kind");
		Objects.requireNonNull(actingUser, "actingUser");
		Objects.requireNonNull(actingUserName, "actingUserName");
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(profile, "profile");
		Objects.requireNonNull(domain, "domain");
		Objects.requireNonNull(bootstrapAdministrator, "bootstrapAdministrator");
		source = List.copyOf(source);
		unitSeqnums = List.copyOf(unitSeqnums);
		generalRepos = List.copyOf(generalRepos);
	}

	/**
	 * Whether the kind agrees with the source, units and repositories, and the source is not the new tenant.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the kind must agree with the source, units and repositories")
	public boolean isKindConsistentWithSource() {
		boolean distinct = new HashSet<>(unitSeqnums).size() == unitSeqnums.size()
			&& new HashSet<>(generalRepos).size() == generalRepos.size();
		boolean notItself = !source.contains(tenant);
		return distinct && notItself && switch (kind) {
			case TEMPLATE -> source.isEmpty() && unitSeqnums.isEmpty() && generalRepos.isEmpty();
			case WHOLE_COPY -> source.size() == 1 && unitSeqnums.isEmpty() && generalRepos.isEmpty();
			case SELECTIVE_COPY -> source.size() == 1 && !unitSeqnums.isEmpty();
			case UNKNOWN -> false;
		};
	}

	/**
	 * Whether the profile is complete.
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a new tenant's profile must be complete")
	public boolean isProfileComplete() {
		return profile.isComplete();
	}
}
