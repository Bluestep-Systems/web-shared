package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * One tenant that runs the package, and the manifest sets of it that do. A tenant that does not run the package is not
 * listed.
 *
 * @param tenant the tenant, {@code U<number>}
 * @param sets   every manifest set of the tenant that runs the package, at least one
 */
public record HarnessConsumerTenant(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull List<@Valid @NotNull HarnessConsumerSet> sets) {

	/** Requires the tenant, and copies the list. */
	public HarnessConsumerTenant {
		Objects.requireNonNull(tenant, "tenant");
		sets = List.copyOf(sets);
	}

	/**
	 * Whether a tenant is listed only for sets it has.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it has at least one
	 */
	@JsonIgnore
	@AssertTrue(message = "a listed tenant runs the package in at least one set")
	public boolean isListedForASet() {
		return !sets.isEmpty();
	}
}
