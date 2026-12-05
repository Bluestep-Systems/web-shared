package dev.bluestep.tokens;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.accesstoken.TokenScope;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/**
 * What a token may be minted with: the checks on the request alone, run before anything is locked or read. Moved from
 * web-global's {@code TenantUserTokenMintPolicy} and generalised over the {@link TokenKind}. The checks against the
 * store (alias taken, the live caps) are {@link PlatformTokens#mint}'s.
 *
 * <ul>
 *   <li><b>Scopes:</b> at least one; each exactly a {@link TokenScope} spelling (no legacy rule: an empty or unknown
 *       set is refused, never widened to {@code mcp}); each one the kind {@linkplain TokenKind#mayHold may hold}.
 *       Stored deduplicated and sorted by spelling.</li>
 *   <li><b>Alias:</b> {@link TokenAlias#of}.</li>
 *   <li><b>Expiry:</b> absent is never; present must be after {@code now}, to the microsecond (as {@code timestamptz}
 *       keeps it, so the mint's answer is what a later list shows).</li>
 *   <li><b>Minter:</b> {@link TokenMinter.System} never mints; an {@link TokenMinter.OrgAdmin} never mints a global
 *       user's token.</li>
 * </ul>
 */
public final class MintPolicy {

	private MintPolicy() {
	}

	/**
	 * Every check, in the order above (minter first).
	 *
	 * @param kind    the token's kind
	 * @param request the request
	 * @param now     the mint's time
	 * @return what to store
	 * @throws TokenRefusedException naming the first rule the request breaks
	 */
	public static MintSpec check(TokenKind kind, MintRequest<?> request, Instant now) {
		minter(kind, request.minter());
		return new MintSpec(TokenAlias.of(request.alias()), scopes(kind, request.scopes()),
				expiry(request.optExpiresAt(), now).orElse(null));
	}

	/**
	 * Whether {@code minter} may mint a token of {@code kind}.
	 *
	 * @throws TokenRefusedException {@link TokenRefusal#MINTER_NOT_ALLOWED} when it may not
	 */
	public static void minter(TokenKind kind, TokenMinter minter) {
		boolean allowed = switch (minter) {
			case TokenMinter.Self _, TokenMinter.GlobalAdmin _ -> true;
			case TokenMinter.OrgAdmin _ -> kind == TokenKind.TENANT_USER;
			case TokenMinter.System _ -> false;
		};
		if (!allowed) {
			throw new TokenRefusedException(TokenRefusal.MINTER_NOT_ALLOWED,
					minter instanceof TokenMinter.System
							? "A token is minted by a person, never by the platform."
							: "An organization administrator may not mint this token.");
		}
	}

	/**
	 * The scopes to store for a requested set.
	 *
	 * @return the scopes, deduplicated and sorted by spelling
	 * @throws TokenRefusedException {@link TokenRefusal#NO_SCOPE} for an empty set, {@link TokenRefusal#UNKNOWN_SCOPE}
	 *         for a null or a value outside the vocabulary, {@link TokenRefusal#SCOPE_NOT_ALLOWED} naming the first
	 *         scope the kind may not hold
	 */
	public static List<TokenScope> scopes(TokenKind kind, Collection<? extends @Nullable String> requested) {
		if (requested.isEmpty()) {
			throw new TokenRefusedException(TokenRefusal.NO_SCOPE, "A token needs at least one scope.");
		}
		EnumSet<TokenScope> scopes = EnumSet.noneOf(TokenScope.class);
		for (String value : requested) {
			if (value == null) {
				throw new TokenRefusedException(TokenRefusal.UNKNOWN_SCOPE, "A scope may not be null.");
			}
			TokenScope scope = TokenScope.fromWire(value).orElseThrow(() -> new TokenRefusedException(
					TokenRefusal.UNKNOWN_SCOPE, value, "A requested scope is not a platform token scope."));
			if (!kind.mayHold(scope)) {
				throw new TokenRefusedException(TokenRefusal.SCOPE_NOT_ALLOWED, scope.wire(),
						"The " + scope.wire() + " scope may be held only by a BlueStep account's token.");
			}
			scopes.add(scope);
		}
		return scopes.stream().sorted(Comparator.comparing(TokenScope::wire)).toList();
	}

	/**
	 * The expiry to store.
	 *
	 * @return the expiry to the microsecond; empty for never
	 * @throws TokenRefusedException {@link TokenRefusal#EXPIRY_NOT_IN_FUTURE} for an expiry at or before {@code now}
	 */
	public static Optional<Instant> expiry(Optional<Instant> requested, Instant now) {
		if (requested.isEmpty()) {
			return Optional.empty();
		}
		Instant at = requested.get().truncatedTo(ChronoUnit.MICROS);
		if (!at.isAfter(now)) {
			throw new TokenRefusedException(TokenRefusal.EXPIRY_NOT_IN_FUTURE, "The expiry must be in the future.");
		}
		return Optional.of(at);
	}
}
