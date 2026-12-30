package dev.bluestep.global.dto.tenantrequest;

import java.util.List;

/**
 * {@code GET /tenant-requests/templates} (6.64.0): the templates, the ready ones first.
 *
 * @param templates the templates
 */
public record TenantTemplateList(List<TenantTemplateView> templates) {

	/** Copies the list; an omitted one is empty. */
	public TenantTemplateList {
		templates = templates == null ? List.of() : List.copyOf(templates);
	}
}
