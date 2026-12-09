package dev.bluestep.global.dto.tenantprovisioning;

import java.util.List;

/**
 * {@code GET /tenant-provisioning/namespaces} (6.38.0): every fleet namespace, in name order, and whether each can take
 * a create or a copy now.
 *
 * @param namespaces the namespaces
 */
public record TenantProvisioningNamespaces(List<TenantProvisioningNamespace> namespaces) {

	/** Copies the list; an omitted one is empty. */
	public TenantProvisioningNamespaces {
		namespaces = namespaces == null ? List.of() : List.copyOf(namespaces);
	}
}
