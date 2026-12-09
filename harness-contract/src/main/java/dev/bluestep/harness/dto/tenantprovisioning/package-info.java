/**
 * The harness's tenant-provisioning operations (1.3.0, CU-1k5g91bucgw, umbrella CU-1k5g91bucgv): web-global creating a
 * tenant from web's template, or copying one whole or by units, through the web of the namespace the new tenant goes
 * to. Seven operations under {@code /harness/tenant-provisioning/} ({@link dev.bluestep.harness.HarnessPaths}):
 *
 * <ul>
 *   <li>{@code GET namespace}: {@link HarnessProvisioningNamespace}, the namespace's facts (asked of each candidate
 *       destination);</li>
 *   <li>{@code GET sources/{tenantId}}: {@link HarnessProvisioningSource}, the source's profile and units (asked of the
 *       source's namespace);</li>
 *   <li>{@code GET usernames?name=[&source=]}: {@link HarnessUsernameCheck}, whether the bootstrap administrator's
 *       username is free (asked of the source's namespace for a copy, of the destination's for the template);</li>
 *   <li>{@code GET preflight[?source=]}: {@link HarnessPreflight}, disk space and compatibility (destination);</li>
 *   <li>{@code POST jobs}: {@link HarnessProvisioningRequest}, answered {@link HarnessProvisioningAccepted} (destination);</li>
 *   <li>{@code GET jobs?id=&id=}: {@link HarnessProvisioningJobs}, up to 50 jobs at once (destination);</li>
 *   <li>{@code POST jobs/{requestId}/trash}: {@link HarnessTrashRequest}, answered {@link HarnessTrashOutcome}
 *       (destination).</li>
 * </ul>
 *
 * <p>Tenants are addressed by tenant id ({@code U<number>}, {@link dev.bluestep.harness.HarnessPaths#TENANT_ID_PATTERN}),
 * as 1.2.0 addresses them. A job is addressed by web-global's request id, a lowercase UUID
 * ({@link dev.bluestep.harness.HarnessPaths#REQUEST_ID_PATTERN}), which web makes the job row's id: a submit repeated
 * with the same body answers the same job ({@link HarnessSubmitState#ALREADY_ACCEPTED}), one with a different body is
 * refused ({@link HarnessProvisioningRefusalCode#REQUEST_ID_CONFLICT}).</p>
 *
 * <h2>What never travels here</h2>
 *
 * <p>No password, in any direction: the engine makes the tenant's bootstrap administrator a locked account with a
 * random password it generates and discards, and the first person to administer the tenant comes through web-global's
 * invitation or grant. No stack trace, SQL statement or credential: every message is one line of plain text for a
 * fleet super ({@link HarnessProvisioningRefusal#SENTENCE}). A profile's contact details print redacted.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent: an optional value is a list of at most one
 * element, and an answer with nothing to say carries an empty list.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.tenantprovisioning;

import org.jspecify.annotations.NullMarked;
