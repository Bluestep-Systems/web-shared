package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

import org.jspecify.annotations.Nullable;

/**
 * One fleet namespace, and whether it can take a create or a copy now (6.38.0): its web offers the harness's 1.3.0 and
 * answered its namespace facts. {@code GET /tenant-provisioning/namespaces} answers every namespace
 * ({@link TenantProvisioningNamespaces}).
 *
 * @param name                the namespace, {@code b6p-NN}
 * @param available           whether it can take a copy now
 * @param templateAvailable   whether it can also build a tenant from the template now; false when not available
 * @param unavailableReason   why not ({@code NAMESPACE_UNAVAILABLE}); absent when available
 * @param defaultDomainSuffix the domain a tenant's host is built under here when its reseller names none; absent when
 *                            the namespace did not answer
 * @param postgresMajor       its PostgreSQL major version; absent when the namespace did not answer
 */
public record TenantProvisioningNamespace(String name, boolean available, boolean templateAvailable,
		@Nullable TenantProvisioningReason unavailableReason, @Nullable String defaultDomainSuffix,
		@Nullable Integer postgresMajor) {

	/** Requires the name. */
	public TenantProvisioningNamespace {
		Objects.requireNonNull(name, "name");
	}

	/** {@link #unavailableReason}, as an {@code Optional}. */
	public Optional<TenantProvisioningReason> optUnavailableReason() {
		return Optional.ofNullable(unavailableReason);
	}

	/** {@link #defaultDomainSuffix}, as an {@code Optional}. */
	public Optional<String> optDefaultDomainSuffix() {
		return Optional.ofNullable(defaultDomainSuffix);
	}

	/** {@link #postgresMajor}, as an {@code OptionalInt}. */
	public OptionalInt optPostgresMajor() {
		return postgresMajor == null ? OptionalInt.empty() : OptionalInt.of(postgresMajor);
	}
}
