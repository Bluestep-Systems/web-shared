package dev.bluestep.tokens;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.accesstoken.TokenScope;

/**
 * A mint request {@link MintPolicy} has accepted: what is to be stored, in stored form.
 *
 * @param alias     the alias
 * @param scopes    at least one scope, deduplicated and sorted by {@link TokenScope#wire()}
 * @param expiresAt when it stops working, to the microsecond; null for never
 */
public record MintSpec(TokenAlias alias, List<TokenScope> scopes, @Nullable Instant expiresAt) {

	/** Copies {@code scopes}. */
	public MintSpec {
		scopes = List.copyOf(scopes);
	}

	/** {@link #expiresAt}, as an {@code Optional}: empty for never. */
	public Optional<Instant> optExpiresAt() {
		return Optional.ofNullable(expiresAt);
	}
}
