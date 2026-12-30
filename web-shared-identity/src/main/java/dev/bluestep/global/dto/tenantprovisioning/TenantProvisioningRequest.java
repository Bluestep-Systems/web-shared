package dev.bluestep.global.dto.tenantprovisioning;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.domain.DomainPrefix;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * {@code POST /tenant-provisioning/requests} (6.38.0, 201): create a tenant from the template (no {@link #source}), or
 * copy one whole ({@link #unitSeqnums} empty, or naming every unit of the source) or by units. The acting true-super
 * and their step-up ticket ride in headers. Answers the {@link TenantProvisioningJob}; a repeated
 * {@link #idempotencyKey} from the same true-super with the same request answers the first job, with a different one
 * {@code IDEMPOTENCY_KEY_REUSED}.
 *
 * <p>No password: the tenant's bootstrap administrator is a locked account no one signs in to, and the person who
 * administers the tenant comes through {@link #administrator}. {@link #toString()} prints no address, phone or
 * contact detail.</p>
 *
 * @param idempotencyKey    the Console's key for this submit, so a double click is one request
 * @param namespace         where the tenant goes, {@code b6p-NN}
 * @param source            the tenant copied from, {@code U<number>}; absent for the template
 * @param unitSeqnums       the source's units to keep, distinct; empty for a whole copy and for the template
 * @param generalRepos      general forge repositories to fork as well (a selective copy only), distinct
 * @param profile           the new tenant's profile, complete
 * @param domainPrefix      the host's prefix, {@link DomainPrefix#PREFIX_PATTERN} with either case and at most
 *                          {@value #MAX_DOMAIN_PREFIX} characters ({@link #MAX_DOMAIN_PREFIX} says why): web-global
 *                          lowercases it and picks the suffix
 * @param administrator     who will administer the tenant
 * @param bootstrapUsername the locked bootstrap administrator's username; absent means {@code administrator}
 * @param tenantRequestId   from 6.64.0: the tenant request this sets up, a UUID; absent for none. With it, the first
 *                          administrator is the account that asked, and {@link #administrator} is not used. Left out of
 *                          the JSON when absent, and it must stay so: web-global tells a repeated submit by a digest of
 *                          the whole body, so a null written out would make a retry read as a different request
 */
public record TenantProvisioningRequest(
		@NotBlank @Size(max = MAX_IDEMPOTENCY_KEY) String idempotencyKey,
		@NotBlank @Size(max = MAX_NAMESPACE) String namespace,
		@Nullable @Pattern(regexp = TENANT_ID_PATTERN) String source,
		@NotNull @Size(max = MAX_UNITS) List<@NotNull @Positive Long> unitSeqnums,
		@NotNull @Size(max = MAX_GENERAL_REPOS) List<@NotBlank @Size(max = MAX_REPO_NAME) String> generalRepos,
		@NotNull @Valid TenantProvisioningProfile profile,
		@NotNull @Size(max = MAX_DOMAIN_PREFIX)
		@Pattern(regexp = DomainPrefix.PREFIX_PATTERN, flags = Pattern.Flag.CASE_INSENSITIVE) String domainPrefix,
		@NotNull @Valid TenantProvisioningAdministratorInput administrator,
		@Nullable @Size(min = 1, max = MAX_USERNAME) String bootstrapUsername,
		@JsonInclude(JsonInclude.Include.NON_NULL)
		@Nullable @Pattern(regexp = REQUEST_ID_PATTERN) String tenantRequestId) {

	/** A tenant id: {@code U} and a positive number without leading zeros. */
	public static final String TENANT_ID_PATTERN = "^U[1-9][0-9]{0,18}$";

	/** A tenant request's id: a UUID in its canonical lower-case form. */
	public static final String REQUEST_ID_PATTERN = "^[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}$";

	/**
	 * The longest domain prefix a provisioned tenant may have: 20, not {@link DomainPrefix#MAX_LENGTH}, because a new
	 * tenant still gets a legacy {@code global.association} row (web-global's tenant-write triggers), whose
	 * {@code domainprefix} column is {@code character varying(20)}, so a longer prefix would fail at insert. It rises
	 * when that table is archived. A longer one is refused {@code DOMAIN_INVALID} (field {@code domainPrefix}).
	 */
	public static final int MAX_DOMAIN_PREFIX = 20;

	/** The longest idempotency key. */
	public static final int MAX_IDEMPOTENCY_KEY = 100;

	/** The longest namespace name. */
	public static final int MAX_NAMESPACE = 63;

	/** The most units a selective copy names. */
	public static final int MAX_UNITS = 1000;

	/** The most general repositories. */
	public static final int MAX_GENERAL_REPOS = 100;

	/** The longest repository name. */
	public static final int MAX_REPO_NAME = 200;

	/** The longest username the wire carries; web's rule may be stricter. */
	public static final int MAX_USERNAME = 100;

	/** Requires every non-optional member, and copies the lists; an omitted list is empty. */
	public TenantProvisioningRequest {
		Objects.requireNonNull(idempotencyKey, "idempotencyKey");
		Objects.requireNonNull(namespace, "namespace");
		Objects.requireNonNull(profile, "profile");
		Objects.requireNonNull(domainPrefix, "domainPrefix");
		Objects.requireNonNull(administrator, "administrator");
		unitSeqnums = unitSeqnums == null ? List.of() : List.copyOf(unitSeqnums);
		generalRepos = generalRepos == null ? List.of() : List.copyOf(generalRepos);
	}

	/** 6.38.0's shape: a tenant nobody's request asked for. */
	public TenantProvisioningRequest(String idempotencyKey, String namespace, @Nullable String source,
			List<Long> unitSeqnums, List<String> generalRepos, TenantProvisioningProfile profile, String domainPrefix,
			TenantProvisioningAdministratorInput administrator, @Nullable String bootstrapUsername) {
		this(idempotencyKey, namespace, source, unitSeqnums, generalRepos, profile, domainPrefix, administrator,
				bootstrapUsername, null);
	}

	/** {@link #source}, as an {@code Optional}. */
	public Optional<String> optSource() {
		return Optional.ofNullable(source);
	}

	/** {@link #bootstrapUsername}, as an {@code Optional}. */
	public Optional<String> optBootstrapUsername() {
		return Optional.ofNullable(bootstrapUsername);
	}

	/** {@link #tenantRequestId}, as an {@code Optional}. */
	public Optional<String> optTenantRequestId() {
		return Optional.ofNullable(tenantRequestId);
	}

	/**
	 * Whether the source, units and repositories agree: the template names no units or repositories, repositories
	 * come only with units, and nothing repeats.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "the source, units and repositories must agree")
	public boolean isShapeConsistent() {
		boolean distinct = new HashSet<>(unitSeqnums).size() == unitSeqnums.size()
				&& new HashSet<>(generalRepos).size() == generalRepos.size();
		boolean templateBare = source != null || unitSeqnums.isEmpty();
		boolean reposWithUnits = generalRepos.isEmpty() || !unitSeqnums.isEmpty();
		return distinct && templateBare && reposWithUnits;
	}

	/**
	 * Whether the profile is complete.
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a new tenant's profile must be complete")
	public boolean isProfileComplete() {
		return profile.complete();
	}
}
