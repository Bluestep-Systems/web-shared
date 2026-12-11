package dev.bluestep.rollout;

import java.util.Objects;

/**
 * A namespace whose web gave the consumer scan no usable answer: named, never dropped (R-108).
 *
 * @param namespace the namespace, as web-global records it
 * @param reason    why, for a caller to branch on
 * @param message   why, in words, one line; never a key or a body
 */
public record UnreadableNamespace(String namespace, UnreadableNamespaceReason reason, String message) {

	/** Requires every component. */
	public UnreadableNamespace {
		Objects.requireNonNull(namespace, "namespace");
		Objects.requireNonNull(reason, "reason");
		Objects.requireNonNull(message, "message");
	}
}
