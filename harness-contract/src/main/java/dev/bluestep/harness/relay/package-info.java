/**
 * The tenant relay's registry (1.11.0): the reviewed GraphQL documents the relay may run on a tenant, and their
 * classification (kind, step-up class, tiers, since), read by web (which runs only these), web-global's app (which
 * applies the step-up class) and its gateway (which picks a document per Console root and checks its tiers). See
 * {@link dev.bluestep.harness.relay.HarnessRelayRegistry}.
 *
 * <p><b>Deprecated since 1.12.0</b>, with every type here: the tenant GraphQL call
 * ({@code POST /harness/tenant-graphql/{tenantId}}) sends Console's own document as text and the tenant's own
 * permission checks are the guard (the relay model ruling of 2026-12-21). The registry stays published until web-global
 * no longer links it (web never served the 1.11.0 relay), then leaves in its own release.</p>
 *
 * <p>Adding or changing a document needs a security review before merge ({@code harness-contract/README.md}): a
 * {@code WRITE} document reaching a new mutation needs that mutation's fetcher read for internal elevation before it is
 * listed.</p>
 *
 * <p>Null-marked: every type in this package is non-null unless explicitly annotated
 * {@link org.jspecify.annotations.Nullable}.</p>
 */
@NullMarked
package dev.bluestep.harness.relay;

import org.jspecify.annotations.NullMarked;
