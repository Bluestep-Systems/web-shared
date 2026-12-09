package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/**
 * web's answer to {@code GET /harness/tenant-provisioning/namespace} (1.3.0): the facts web-global needs about a
 * namespace before it sends a create or a copy there. Reads only, no refusals. {@code 200} with
 * {@code Cache-Control: no-store}. A namespace can take a create or a copy when its handshake offers 1.3.0 and this
 * answers; whether it runs a task-web web cannot tell (a job that stays QUEUED is the sign).
 *
 * @param namespace           the namespace this web serves, which web-global checks is the peer it asked
 * @param defaultDomainSuffix the domain this web builds a site host under when the tenant's reseller names none
 *                            ({@code bluestep.default-domain}), lowercase, without a leading dot
 * @param templateAvailable   whether this web can build a tenant from its template
 * @param postgresMajor       this namespace's PostgreSQL major version, for the "source newer" hint
 */
public record HarnessProvisioningNamespace(
		@NotBlank String namespace,
		@NotNull @Pattern(regexp = HarnessTenantDomain.SUFFIX_PATTERN) String defaultDomainSuffix,
		boolean templateAvailable,
		@Positive int postgresMajor) {

	/** Requires every component. */
	public HarnessProvisioningNamespace {
		Objects.requireNonNull(namespace, "namespace");
		Objects.requireNonNull(defaultDomainSuffix, "defaultDomainSuffix");
	}
}
