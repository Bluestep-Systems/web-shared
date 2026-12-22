package dev.bluestep.harness.relay;

import java.util.Objects;
import java.util.Set;

import dev.bluestep.harness.dto.repositories.HarnessRepositoryActorRole;
import dev.bluestep.harness.dto.tenantrelay.HarnessRelayDocumentRef;

/**
 * One reviewed GraphQL document the tenant relay may run, with its classification, as the registry's manifest
 * ({@code relay/relay-documents.yaml}) declares it and its file ({@code relay/<area>/<id>.graphql}) holds it.
 *
 * @param id          the document's id, lower kebab case, unique across the registry
 * @param area        the Console area it serves, lower kebab case; the folder its file is in
 * @param description one sentence for the reviewer: what it reads or writes, and why that is safe to relay
 * @param kind        whether it reads or writes
 * @param stepUp      what step-up web-global requires before sending it
 * @param tiers       who may call it, a non-empty subset of {@code SUPER} and {@code RESELLER}: the gateway refuses
 *                    anyone else before the call, and web refuses an actor whose role is not here
 * @param since       the harness-contract version that introduced it: web runs it only on a call whose negotiated
 *                    tag is at least this, so the tag names the documents a web carries (the handshake lists none)
 * @param text        the document's text, exactly the file's UTF-8 bytes
 * @param sha256      the SHA-256 of those bytes, lowercase hex: what a relay call names it by
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
public record HarnessRelayDocument(
		String id,
		String area,
		String description,
		HarnessRelayKind kind,
		HarnessRelayStepUp stepUp,
		Set<HarnessRepositoryActorRole> tiers,
		String since,
		String text,
		String sha256) {

	/** Requires every component, and copies the tiers so a document cannot change once built. */
	public HarnessRelayDocument {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(area, "area");
		Objects.requireNonNull(description, "description");
		Objects.requireNonNull(kind, "kind");
		Objects.requireNonNull(stepUp, "stepUp");
		tiers = Set.copyOf(Objects.requireNonNull(tiers, "tiers"));
		Objects.requireNonNull(since, "since");
		Objects.requireNonNull(text, "text");
		Objects.requireNonNull(sha256, "sha256");
	}

	/**
	 * What a relay call names this document by.
	 *
	 * @return its id and hash
	 */
	public HarnessRelayDocumentRef ref() {
		return new HarnessRelayDocumentRef(id, sha256);
	}

	/**
	 * Where its text is, on the classpath of this artifact.
	 *
	 * @return {@code relay/<area>/<id>.graphql}
	 */
	public String resource() {
		return HarnessRelayRegistry.resourceOf(area, id);
	}

	/**
	 * Whether an actor of this role may call it.
	 *
	 * @param role the actor's role
	 * @return whether the role is among the tiers
	 */
	public boolean admits(HarnessRepositoryActorRole role) {
		return tiers.contains(role);
	}
}
