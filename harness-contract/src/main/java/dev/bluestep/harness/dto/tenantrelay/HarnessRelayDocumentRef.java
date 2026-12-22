package dev.bluestep.harness.dto.tenantrelay;

import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Which reviewed document a relay call runs: its id in the registry this artifact ships
 * ({@code dev.bluestep.harness.relay.HarnessRelayRegistry}) and the SHA-256 of its text, never the text. web runs the
 * call only when it carries a document of that id whose text hashes to exactly that, and the call's negotiated tag is
 * at least the document's {@code since}; anything else is {@link HarnessRelayOutcome#DOCUMENT_UNKNOWN}. The handshake
 * lists tags only, so the tag is what tells web-global which documents a tenant's web runs.
 *
 * @param id     the document's id, lower kebab case
 * @param sha256 the SHA-256 of the document's text as UTF-8, 64 lowercase hex digits
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
public record HarnessRelayDocumentRef(
		@NotNull @Pattern(regexp = ID_PATTERN) String id,
		@NotNull @Pattern(regexp = SHA256_PATTERN) String sha256) {

	/** A document id: lower kebab case, at most 64 characters. */
	public static final String ID_PATTERN = "^(?=.{1,64}$)[a-z][a-z0-9]*(-[a-z0-9]+)*$";

	/** A SHA-256 in lowercase hex. */
	public static final String SHA256_PATTERN = "^[0-9a-f]{64}$";

	/** Requires every component. */
	public HarnessRelayDocumentRef {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(sha256, "sha256");
	}
}
