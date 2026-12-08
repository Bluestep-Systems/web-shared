/**
 * Wire shapes for creating and copying tenants from the Console (6.38.0, CU-1k5g91bucgw, umbrella CU-1k5g91bucgv):
 * web-global's routes the gateway calls, fleet supers only, the acting global user in {@code B6P-Acting-Global-User} on
 * every call and the step-up ticket in {@code B6P-Step-Up-Ticket} on every write. web-global answers what it owns
 * (domains, resellers, invitees) itself, and asks each namespace's web the rest over the harness's 1.3.0
 * ({@code dev.bluestep:harness-contract}, package {@code dev.bluestep.harness.dto.tenantprovisioning}). These shapes are
 * web-global's own, not the harness's relayed: they carry its registry (state, administrator, who and when) and its
 * reasons.
 *
 * <ul>
 *   <li>{@code GET /tenant-provisioning/namespaces}: {@link TenantProvisioningNamespaces}.</li>
 *   <li>{@code GET /tenant-provisioning/sources/{tenantId}}: {@link TenantProvisioningSource}.</li>
 *   <li>{@code GET /tenant-provisioning/domain-checks?prefix=&reseller=&namespace=}: {@link TenantProvisioningDomainCheck}
 *       ({@code reseller} as {@code classid:seqnum}).</li>
 *   <li>{@code GET /tenant-provisioning/username-checks?username=&namespace=[&source=]}: {@link TenantProvisioningUsernameCheck}.</li>
 *   <li>{@code POST /tenant-provisioning/invitee-checks}: {@link TenantProvisioningInviteeCheckRequest}, answered
 *       {@link TenantProvisioningInviteeCheck}.</li>
 *   <li>{@code GET /tenant-provisioning/preflight?namespace=[&source=]}: {@link TenantProvisioningPreflight}.</li>
 *   <li>{@code POST /tenant-provisioning/requests} (201): {@link TenantProvisioningRequest}, answered
 *       {@link TenantProvisioningJob}.</li>
 *   <li>{@code GET /tenant-provisioning/requests[?includeClosed=true]}: {@link TenantProvisioningJobs};
 *       {@code GET /tenant-provisioning/requests/{id}}: {@link TenantProvisioningJob}.</li>
 *   <li>{@code POST /tenant-provisioning/requests/{id}/trash}: {@link TenantProvisioningJob}.</li>
 * </ul>
 *
 * <p>Every refusal is a {@link TenantProvisioningRefusal}, with the status its reason names. Every reason shown to a
 * person is a {@link TenantProvisioningReason}: a code and one line of plain text.</p>
 *
 * <h2>What never travels here</h2>
 *
 * <p>No password, in any direction: the new tenant's bootstrap administrator is a locked account, and the person who
 * administers it is invited or granted. Records that carry an address, a phone or a contact's details print them
 * redacted.</p>
 *
 * <h2>Null-marked</h2>
 *
 * <p>Every type in this package is non-null except the members marked {@code @Nullable}.</p>
 */
@NullMarked
package dev.bluestep.global.dto.tenantprovisioning;

import org.jspecify.annotations.NullMarked;
