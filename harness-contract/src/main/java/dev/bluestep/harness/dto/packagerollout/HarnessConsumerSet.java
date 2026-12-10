package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.dto.tenantprovisioning.HarnessProvisioningJob;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * One manifest set of a tenant that runs a package: what the set's latest apply recorded about it. Enough for the
 * gateway to decide, with no logic of web's, whether a push could change the set.
 *
 * @param set            the manifest set
 * @param requirement    the requirement the package was resolved from, as stated
 * @param also           every other requirement the closure made of the package, as stated, which the set is held to
 *                       as well; empty when it has none, or when its lock was recorded before they were kept
 * @param lockedCommit   at most one element: the commit the package resolved to; empty when the set's manifest was
 *                       recorded before locks existed, so it states a requirement but has no lock (a gateway then
 *                       tests the set against any push its requirement could follow)
 * @param lockedVersion  at most one element: the version that commit is, when it carries a version tag; empty when it
 *                       carries none, and always empty when there is no locked commit
 * @param taken          how the set takes the package: itself, through another package, or by a script's source
 * @param basis          the set's latest recorded apply, by its history commit: the state a rollout's test is made
 *                       against, so a later apply by anyone is told from this one
 * @param appliedAt      when that apply was recorded, UTC ISO-8601 ending {@code Z}
 */
public record HarnessConsumerSet(
		@NotNull @Valid HarnessSetName set,
		@NotNull @Valid HarnessRequirement requirement,
		@NotNull List<@Valid @NotNull HarnessRequirement> also,
		@NotNull List<@Valid @NotNull HarnessCommitSha> lockedCommit,
		@NotNull List<@Valid @NotNull HarnessPackageVersion> lockedVersion,
		@NotNull HarnessTaken taken,
		@NotNull @Valid HarnessCommitSha basis,
		@NotNull @Pattern(regexp = HarnessProvisioningJob.INSTANT_PATTERN) String appliedAt) {

	/** Requires every component, and copies the lists. */
	public HarnessConsumerSet {
		Objects.requireNonNull(set, "set");
		Objects.requireNonNull(requirement, "requirement");
		Objects.requireNonNull(taken, "taken");
		Objects.requireNonNull(basis, "basis");
		Objects.requireNonNull(appliedAt, "appliedAt");
		lockedCommit = List.copyOf(lockedCommit);
		also = List.copyOf(also);
		lockedVersion = List.copyOf(lockedVersion);
	}

	/**
	 * Whether the locked commit and version are each at most one element, and a version comes only with a commit.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a set has at most one locked commit and one locked version, and a version only with a commit")
	public boolean isLockIsConsistent() {
		return lockedCommit.size() <= 1 && lockedVersion.size() <= 1 && (lockedVersion.isEmpty() || !lockedCommit.isEmpty());
	}
}
