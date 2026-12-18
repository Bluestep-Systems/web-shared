/**
 * The tenant relay's registry (1.11.0): the reviewed GraphQL documents the relay may run on a tenant, and their
 * classification (kind, step-up class, tiers, since), read by web (which runs only these), web-global's app (which
 * applies the step-up class) and its gateway (which picks a document per Console root and checks its tiers). See
 * {@link dev.bluestep.harness.relay.HarnessRelayRegistry}.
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
