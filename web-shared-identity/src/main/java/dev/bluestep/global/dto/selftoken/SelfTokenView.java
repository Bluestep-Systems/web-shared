package dev.bluestep.global.dto.selftoken;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * One of the owner's tokens, as {@code GET /self-tokens} lists it (6.5.0). The secret and its hash are never
 * part of it.
 *
 * @param id         the token's stable id, what {@code DELETE} and {@code /rotations} address
 * @param alias      the owner's name for it, unique per owner
 * @param scopes     the EFFECTIVE scopes, each a {@code TokenScope} wire spelling, sorted (web-global's legacy rule
 *                   applied; values outside the vocabulary are not sent). Strings, as in {@code TokenCheckResponse},
 *                   so a reader older than the app ignores a scope it does not know
 * @param createdAt  when it was minted; absent for a token minted before 6.5.0 (web-global did not record it)
 * @param expiresAt  when it stops working, possibly in the past (expired tokens are listed so they can be
 *                   revoked); absent when it never expires
 * @param lastUsedAt when it last authenticated, approximately (stamped at most every 12 hours); absent if never
 * @param current    whether this is the token presenting the request
 * @param refreshable (6.24.0, CU-1k5g91btqvr) whether a rotation may give it a new lifetime; absent from a
 *                   web-global before 6.24.0, which a reader must not take as {@code false} ({@link #optRefreshable})
 */
public record SelfTokenView(UUID id, String alias, List<String> scopes, @Nullable Instant createdAt,
		@Nullable Instant expiresAt, @Nullable Instant lastUsedAt, boolean current,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean refreshable) {

	/** Jackson binds an omitted array to null whatever the null-marking says; absent means no scopes. */
	public SelfTokenView {
		scopes = scopes == null ? List.of() : List.copyOf(scopes);
	}

	/** A view without the 6.24.0 flag (a web-global before it). */
	public SelfTokenView(UUID id, String alias, List<String> scopes, @Nullable Instant createdAt,
			@Nullable Instant expiresAt, @Nullable Instant lastUsedAt, boolean current) {
		this(id, alias, scopes, createdAt, expiresAt, lastUsedAt, current, null);
	}

	/** {@link #refreshable}, as an {@code Optional}: empty when web-global did not say. */
	public Optional<Boolean> optRefreshable() {
		return Optional.ofNullable(refreshable);
	}

	/** {@link #createdAt}, as an {@code Optional}. */
	public Optional<Instant> optCreatedAt() {
		return Optional.ofNullable(createdAt);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty when the token never expires. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/** {@link #lastUsedAt}, as an {@code Optional}: empty when it was never used. */
	public Optional<Instant> optLastUsedAt() {
		return Optional.ofNullable(lastUsedAt);
	}
}
