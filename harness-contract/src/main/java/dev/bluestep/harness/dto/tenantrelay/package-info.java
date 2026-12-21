/**
 * The harness's tenant GraphQL call (1.12.0, Console tenant administration): web-global, for BlueStep super users and
 * reseller super users in Console, running one GraphQL operation on a tenant's own schema as the acting global user,
 * under {@code POST /harness/tenant-graphql/{tenantId}}; and its deprecated predecessor, the 1.11.0 tenant relay
 * ({@code POST /harness/tenant-relay/{tenantId}}), which ran only documents of a reviewed registry.
 *
 * <p>The 1.12.0 body ({@link dev.bluestep.harness.dto.tenantrelay.HarnessTenantGraphQlRequest}) carries the document's
 * text, the operation's type and name as web-global's own parse found them, its variables, and the call's origin,
 * which web-global stamps itself; the answer ({@link dev.bluestep.harness.dto.tenantrelay.HarnessTenantRelayAnswer}) is
 * an outcome, the result's data and the refusals. The tenant seats the acting user through its own sign-in funnel and
 * runs the document as them, so the tenant's own checks decide everything: Console can never do more there than the
 * person could at sign-in.</p>
 *
 * <p>Two values here are untyped JSON (the variables and the data), checked by
 * {@link dev.bluestep.harness.dto.tenantrelay.HarnessRelayJson} for their shape, depth and size. They exist on this
 * internal wire only; Console types the tenant's answer against the tenant's own schema.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent except a JSON {@code null} inside the
 * variables or the data: a value that may be missing is a list of at most one element.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.tenantrelay;

import org.jspecify.annotations.NullMarked;
