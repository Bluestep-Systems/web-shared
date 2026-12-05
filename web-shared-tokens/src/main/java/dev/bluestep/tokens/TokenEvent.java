package dev.bluestep.tokens;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.accesstoken.TokenScope;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/**
 * One mint or revoke, as {@link TokenStore#appendEvent} records it, in the same transaction as the change. Moved from
 * web-global's {@code TenantUserTokenEvent}. Never a secret: the token appears by its id only. Every event names its
 * actor; {@link TokenMinter.System} may only revoke.
 *
 * @param kind    mint or revoke
 * @param tokenId the token's id
 * @param actor   who acted
 * @param scopes  the token's scopes at the time
 * @param at      when
 */
public record TokenEvent(Kind kind, UUID tokenId, TokenMinter actor, List<TokenScope> scopes, Instant at) {

	/** What happened to the token. */
	public enum Kind {
		/** It was minted. */
		MINT,
		/** It was revoked (deleted). */
		REVOKE
	}

	/**
	 * Holds the rule that the platform never mints.
	 *
	 * @throws TokenRefusedException {@link TokenRefusal#MINTER_NOT_ALLOWED} for a mint whose actor is
	 *         {@link TokenMinter.System}
	 */
	public TokenEvent {
		scopes = List.copyOf(scopes);
		if (kind == Kind.MINT && actor instanceof TokenMinter.System) {
			throw new TokenRefusedException(TokenRefusal.MINTER_NOT_ALLOWED,
					"A token is minted by a person, never by the platform.");
		}
	}

	/**
	 * The mint of {@code token}, by its minter, at its creation.
	 *
	 * @return the event
	 */
	public static TokenEvent minted(NewToken<?> token) {
		return new TokenEvent(Kind.MINT, token.id(), token.minter(), token.scopes(), token.createdAt());
	}

	/**
	 * The revoke of {@code token} by {@code revoker}.
	 *
	 * @param revoker who revoked it: a person, or {@link TokenMinter.System} for a revoke no person ran
	 * @return the event
	 */
	public static <O extends TokenOwner> TokenEvent revoked(IssuedToken<O> token, TokenMinter revoker, Instant at) {
		return new TokenEvent(Kind.REVOKE, token.id(), revoker, token.scopes(), at);
	}
}
