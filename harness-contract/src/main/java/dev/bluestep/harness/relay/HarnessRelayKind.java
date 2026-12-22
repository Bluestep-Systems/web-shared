package dev.bluestep.harness.relay;

/**
 * Whether a relay document reads or writes: a {@code query} or a {@code mutation}.
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
public enum HarnessRelayKind {

	/** A {@code query}: changes nothing; step-up {@link HarnessRelayStepUp#NONE}. */
	READ,

	/**
	 * A {@code mutation}: step-up {@link HarnessRelayStepUp#WINDOW} or {@link HarnessRelayStepUp#SPEND}, and, unless it
	 * creates, a {@code $expectedVersion: Int!} variable it passes in its one top-level mutation field's arguments.
	 */
	WRITE
}
