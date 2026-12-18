/**
 * The harness's tenant relay (1.11.0, Console tenant administration, Phase 0): web-global, for BlueStep super users
 * and reseller super users in Console, running one reviewed GraphQL document on a tenant as the acting global user,
 * under {@code POST /harness/tenant-relay/{tenantId}}.
 *
 * <p>The body ({@link dev.bluestep.harness.dto.tenantrelay.HarnessTenantRelayRequest}) names a document of the
 * registry this artifact ships ({@link dev.bluestep.harness.relay.HarnessRelayRegistry}) by id and hash, never by
 * text, and carries its variables; the answer ({@link dev.bluestep.harness.dto.tenantrelay.HarnessTenantRelayAnswer})
 * is an outcome, the result's data and the refusals. The tenant seats the acting user through its own sign-in funnel
 * and runs the document as them, so the tenant's own checks decide everything: Console can never do more there than
 * the person could at sign-in.</p>
 *
 * <p>Two values here are untyped JSON (the variables and the data), checked by
 * {@link dev.bluestep.harness.dto.tenantrelay.HarnessRelayJson} for their shape, depth and size. They exist on this
 * internal wire only; Console's own schema stays typed.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}. Nothing on this wire is absent except a JSON {@code null} inside the
 * variables or the data: a value that may be missing is a list of at most one element.</p>
 */
@NullMarked
package dev.bluestep.harness.dto.tenantrelay;

import org.jspecify.annotations.NullMarked;
