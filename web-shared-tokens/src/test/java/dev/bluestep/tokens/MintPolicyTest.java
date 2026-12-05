package dev.bluestep.tokens;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.accesstoken.TokenScope;
import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/** Every refusal {@link MintPolicy} makes, and what it stores when it accepts. */
class MintPolicyTest {

	private static final Instant NOW = Instant.parse("2026-12-05T12:00:00Z");
	private static final TokenOwner.TenantUserOwner TENANT_USER =
			new TokenOwner.TenantUserOwner(new TenantKey(TenantKey.CLASSID, 7), new TenantUserKey(222_222, 42));
	private static final TokenOwner.GlobalOwner GLOBAL_USER =
			new TokenOwner.GlobalOwner(new GlobalUserKey(111_111, 9));

	@Test
	void acceptsAndStoresScopesDeduplicatedAndSorted() {
		MintSpec spec = MintPolicy.check(TokenKind.TENANT_USER, request(List.of("mcp", "gql:read", "mcp", "emails:read"),
				"  laptop ", Optional.of(NOW.plusSeconds(60).plusNanos(1_234_567))), NOW);
		assertThat(spec.scopes()).containsExactly(TokenScope.EMAILS_READ, TokenScope.GQL_READ, TokenScope.MCP);
		assertThat(spec.alias().value()).isEqualTo("laptop");
		assertThat(spec.optExpiresAt()).contains(NOW.plusSeconds(60).plusNanos(1_234_000));
	}

	@Test
	void absentExpiryIsNever() {
		assertThat(MintPolicy.check(TokenKind.TENANT_USER, request(List.of("mcp"), "a", Optional.empty()), NOW)
				.optExpiresAt()).isEmpty();
	}

	@Test
	void refusesNoScope() {
		refused(() -> MintPolicy.scopes(TokenKind.TENANT_USER, List.of()), TokenRefusal.NO_SCOPE);
	}

	@Test
	void refusesAnUnknownScopeAndEchoesIt() {
		TokenRefusedException e = refused(() -> MintPolicy.scopes(TokenKind.GLOBAL_USER, List.of("mcp", "future:read")),
				TokenRefusal.UNKNOWN_SCOPE);
		assertThat(e.scope()).contains("future:read");
	}

	@Test
	void refusesANullScope() {
		TokenRefusedException e = refused(() -> MintPolicy.scopes(TokenKind.GLOBAL_USER, Arrays.asList("mcp", null)),
				TokenRefusal.UNKNOWN_SCOPE);
		assertThat(e.scope()).isEmpty();
	}

	@Test
	void doesNotEchoAnUnprintableOrLongValue() {
		assertThat(refused(() -> MintPolicy.scopes(TokenKind.GLOBAL_USER, List.of("x\ny")), TokenRefusal.UNKNOWN_SCOPE)
				.scope()).isEmpty();
		assertThat(refused(() -> MintPolicy.scopes(TokenKind.GLOBAL_USER, List.of("x".repeat(65))),
				TokenRefusal.UNKNOWN_SCOPE).scope()).isEmpty();
	}

	@Test
	void legacyRuleIsNotAppliedAtMint() {
		refused(() -> MintPolicy.scopes(TokenKind.GLOBAL_USER, List.of("vicarious")), TokenRefusal.UNKNOWN_SCOPE);
	}

	@Test
	void refusesAGlobalOnlyScopeOnATenantUsersToken() {
		TokenRefusedException e = refused(() -> MintPolicy.scopes(TokenKind.TENANT_USER, List.of("mcp", "tokens:self")),
				TokenRefusal.SCOPE_NOT_ALLOWED);
		assertThat(e.scope()).contains("tokens:self");
	}

	@Test
	void aGlobalUsersTokenMayHoldEveryScope() {
		List<String> every = Arrays.stream(TokenScope.values()).map(TokenScope::wire).toList();
		assertThat(MintPolicy.scopes(TokenKind.GLOBAL_USER, every)).hasSize(TokenScope.values().length);
	}

	@Test
	void tenantUsersMayHoldExactlyTheTenantUsableScopes() {
		for (TokenScope scope : TokenScope.values()) {
			assertThat(TokenKind.TENANT_USER.mayHold(scope)).as(scope.wire())
					.isEqualTo(scope.audience().tenantUsable());
		}
	}

	@Test
	void refusesABlankAlias() {
		refused(() -> TokenAlias.of("   "), TokenRefusal.ALIAS_INVALID);
	}

	@Test
	void refusesALongAlias() {
		assertThat(TokenAlias.of("é".repeat(64)).value()).hasSize(64);
		refused(() -> TokenAlias.of("a".repeat(65)), TokenRefusal.ALIAS_INVALID);
	}

	@Test
	void refusesAControlCharacterInTheAlias() {
		refused(() -> TokenAlias.of("lap\ttop"), TokenRefusal.ALIAS_INVALID);
	}

	@Test
	void aStoredAliasMustAlreadyBeTrimmed() {
		refused(() -> new TokenAlias(" laptop"), TokenRefusal.ALIAS_INVALID);
	}

	@Test
	void refusesAnExpiryNotInTheFuture() {
		refused(() -> MintPolicy.expiry(Optional.of(NOW), NOW), TokenRefusal.EXPIRY_NOT_IN_FUTURE);
		refused(() -> MintPolicy.expiry(Optional.of(NOW.minusSeconds(1)), NOW), TokenRefusal.EXPIRY_NOT_IN_FUTURE);
		// Sub-microsecond after now truncates to now.
		refused(() -> MintPolicy.expiry(Optional.of(NOW.plusNanos(999)), NOW), TokenRefusal.EXPIRY_NOT_IN_FUTURE);
	}

	@Test
	void systemNeverMints() {
		for (TokenKind kind : TokenKind.values()) {
			refused(() -> MintPolicy.minter(kind, new TokenMinter.System()), TokenRefusal.MINTER_NOT_ALLOWED);
		}
	}

	@Test
	void anOrgAdminNeverMintsAGlobalUsersToken() {
		TokenMinter admin = new TokenMinter.OrgAdmin(new TenantUserKey(222_222, 1));
		refused(() -> MintPolicy.minter(TokenKind.GLOBAL_USER, admin), TokenRefusal.MINTER_NOT_ALLOWED);
		MintPolicy.minter(TokenKind.TENANT_USER, admin);
	}

	@Test
	void selfAndGlobalAdminMintEitherKind() {
		for (TokenKind kind : TokenKind.values()) {
			MintPolicy.minter(kind, new TokenMinter.Self());
			MintPolicy.minter(kind, new TokenMinter.GlobalAdmin(new GlobalUserKey(111_111, 1)));
		}
	}

	@Test
	void checkRefusesTheMinterFirst() {
		MintRequest<TokenOwner.GlobalOwner> bad = MintRequest.of(GLOBAL_USER, "", List.of(), Optional.empty(),
				new TokenMinter.System());
		refused(() -> MintPolicy.check(TokenKind.GLOBAL_USER, bad, NOW), TokenRefusal.MINTER_NOT_ALLOWED);
	}

	@Test
	void refusalsNameNoOwner() {
		TokenRefusedException e = refused(() -> MintPolicy.check(TokenKind.TENANT_USER,
				request(List.of("registry:read"), "a", Optional.empty()), NOW), TokenRefusal.SCOPE_NOT_ALLOWED);
		assertThat(e.getMessage()).doesNotContain("222222", "42", "7");
		assertThat(e.getStackTrace()).isEmpty();
	}

	private static MintRequest<TokenOwner.TenantUserOwner> request(List<String> scopes, String alias,
			Optional<Instant> expiresAt) {
		return MintRequest.of(TENANT_USER, alias, scopes, expiresAt, new TokenMinter.Self());
	}

	static TokenRefusedException refused(ThrowingCallable call, TokenRefusal reason) {
		Throwable thrown = org.assertj.core.api.Assertions.catchThrowable(call);
		assertThat(thrown).isInstanceOf(TokenRefusedException.class);
		TokenRefusedException e = (TokenRefusedException) thrown;
		assertThat(e.reason()).isEqualTo(reason);
		return e;
	}
}
