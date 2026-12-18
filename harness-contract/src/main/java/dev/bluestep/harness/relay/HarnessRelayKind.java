package dev.bluestep.harness.relay;

/** Whether a relay document reads or writes: a {@code query} or a {@code mutation}. */
public enum HarnessRelayKind {

	/** A {@code query}: changes nothing; step-up {@link HarnessRelayStepUp#NONE}. */
	READ,

	/**
	 * A {@code mutation}: step-up {@link HarnessRelayStepUp#WINDOW} or {@link HarnessRelayStepUp#SPEND}, and, unless it
	 * creates, a {@code $expectedVersion: Int!} variable it passes in its one top-level mutation field's arguments.
	 */
	WRITE
}
