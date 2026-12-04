package dev.bluestep.global.dto.consoleglobaluser;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * One access token's metadata, as the Console lists an account's tokens (from 6.13.0). Named by its row's {@code id}
 * only: <b>never its secret and never its hash</b>, which is the token's identity to web-global and so as good as the
 * token on any surface that looks one up by it.
 *
 * @param id         the token row's id
 * @param alias      the owner's label for it
 * @param scopes     the scopes as stored, in order
 * @param createdAt  when it was minted; absent for a row older than the column
 * @param expiresAt  when it stops working; absent for a token that never expires
 * @param lastUsedAt when it last authenticated a request; absent until it first does
 * @param live       whether it would authenticate now: unexpired and its owner enabled
 * @param refreshable (6.24.0, CU-1k5g91btqvr) whether a rotation may give it a new lifetime; absent from a
 *                   web-global before 6.24.0, which a reader must not take as {@code false} ({@link #optRefreshable})
 */
public record ConsoleAccessToken(
		UUID id,
		String alias,
		List<String> scopes,
		@Nullable Instant createdAt,
		@Nullable Instant expiresAt,
		@Nullable Instant lastUsedAt,
		boolean live,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Boolean refreshable) {

	/** Requires the id and alias, and copies the scopes. */
	public ConsoleAccessToken {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(alias, "alias");
		scopes = scopes == null ? List.of() : List.copyOf(scopes);
	}

	/** A token without the 6.24.0 flag (a web-global before it). */
	public ConsoleAccessToken(UUID id, String alias, List<String> scopes, @Nullable Instant createdAt,
			@Nullable Instant expiresAt, @Nullable Instant lastUsedAt, boolean live) {
		this(id, alias, scopes, createdAt, expiresAt, lastUsedAt, live, null);
	}

	/** {@link #refreshable}, as an {@code Optional}: empty when web-global did not say. */
	public Optional<Boolean> optRefreshable() {
		return Optional.ofNullable(refreshable);
	}

	/** {@link #createdAt}, as an {@code Optional}. */
	public Optional<Instant> optCreatedAt() {
		return Optional.ofNullable(createdAt);
	}

	/** {@link #expiresAt}, as an {@code Optional}. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}

	/** {@link #lastUsedAt}, as an {@code Optional}. */
	public Optional<Instant> optLastUsedAt() {
		return Optional.ofNullable(lastUsedAt);
	}
}
