package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * web's answer to {@code GET /harness/package-consumers?package=<repo>} (1.4.0): who in this namespace runs the
 * package, from what each tenant's latest applies recorded. Answered per namespace, with no acting user; it reads and
 * writes nothing. {@code 200}; {@code Cache-Control: no-store}. A package nobody runs is an empty list, not an error; a tenant or set web could not read is listed in {@code unreadable}, never skipped.
 *
 * @param pkg     the package asked about
 * @param tenants every tenant of the namespace that runs it, each with its sets
 * @param unreadable every tenant or set web could not read, so it is not known whether it runs the package; a caller
 *                   that needs the whole answer fails closed when this is not empty
 */
public record HarnessPackageConsumers(
		@NotNull @Valid HarnessPackageName pkg,
		@NotNull List<@Valid @NotNull HarnessConsumerTenant> tenants,
		@NotNull List<@Valid @NotNull HarnessUnreadableConsumer> unreadable) {

	/** Requires the package, and copies the list so an answer cannot change once built. */
	public HarnessPackageConsumers {
		Objects.requireNonNull(pkg, "pkg");
		tenants = List.copyOf(tenants);
		unreadable = List.copyOf(unreadable);
	}
}
