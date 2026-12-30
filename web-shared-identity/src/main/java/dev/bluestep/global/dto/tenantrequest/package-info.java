/**
 * Wire shapes for asking for a tenant (6.64.0, CU-1k5g91byd14): a person with an account asks, a true super declines or
 * sets the tenant up. web-global's routes the gateway calls, the acting global user in {@code B6P-Acting-Global-User}.
 *
 * <ul>
 *   <li>{@code GET /tenant-requests/templates}: {@link TenantTemplateList}, any enabled account.</li>
 *   <li>{@code GET /tenant-requests/mine}: {@link TenantRequestList}; {@code POST /tenant-requests/mine} (201):
 *       {@link TenantRequestCreate}, answered {@link TenantRequestView};
 *       {@code POST /tenant-requests/mine/{id}/withdraw}: {@link TenantRequestView}. Any enabled account, its own.</li>
 *   <li>{@code GET /tenant-requests[?status=]}: {@link TenantRequestList}; {@code GET /tenant-requests/{id}}:
 *       {@link TenantRequestView}; {@code POST /tenant-requests/{id}/decline}: {@link TenantRequestDecline}, answered
 *       {@link TenantRequestView}. True supers.</li>
 * </ul>
 *
 * <p>Setting up is a provisioning request that names the tenant request:
 * {@link dev.bluestep.global.dto.tenantprovisioning.TenantProvisioningRequest#tenantRequestId}. Every refusal is a
 * {@link TenantRequestRefusal}. Records that carry what a person typed print it redacted.</p>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.tenantrequest;

import org.jspecify.annotations.NullMarked;
