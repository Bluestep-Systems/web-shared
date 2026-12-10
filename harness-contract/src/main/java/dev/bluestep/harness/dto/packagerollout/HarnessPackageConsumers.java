package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import dev.bluestep.harness.dto.packagepromotion.HarnessRepoName;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * web's answer to {@code GET /harness/package-consumers?package=<repo>} (1.4.0): who in this namespace runs the
 * package, from what each tenant's latest applies recorded. Answered per namespace, with no acting user; it reads and
 * writes nothing. {@code 200}; {@code Cache-Control: no-store}. A package nobody runs is an empty list, not an error.
 *
 * @param pkg     the package asked about
 * @param tenants every tenant of the namespace that runs it, each with its sets
 */
public record HarnessPackageConsumers(
		@NotNull @Valid HarnessRepoName pkg,
		@NotNull List<@Valid @NotNull HarnessConsumerTenant> tenants) {

	/** Requires the package, and copies the list so an answer cannot change once built. */
	public HarnessPackageConsumers {
		Objects.requireNonNull(pkg, "pkg");
		tenants = List.copyOf(tenants);
	}
}
