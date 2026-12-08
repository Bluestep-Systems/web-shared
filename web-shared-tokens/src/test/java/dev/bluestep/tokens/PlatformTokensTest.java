package dev.bluestep.tokens;

import static dev.bluestep.tokens.MintPolicyTest.refused;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.accesstoken.TokenOwner;
import dev.bluestep.global.dto.accesstoken.TokenScope;
import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;
import dev.bluestep.global.dto.tenantusertoken.TokenMinter;

/** The flows over the store interface: limits, alias, events, revoke, lookup and routing, against an in-memory fake. */
class PlatformTokensTest {

	private static final Instant NOW = Instant.parse("2026-12-05T12:00:00.123456789Z");
	private static final Instant NOW_MICROS = Instant.parse("2026-12-05T12:00:00.123456Z");
	private static final TenantKey TENANT = new TenantKey(TenantKey.CLASSID, 7);
	private static final TokenOwner.TenantUserOwner ADA = tenantUser(42);
	private static final TokenOwner.TenantUserOwner BOB = tenantUser(43);
	private static final TokenOwner.GlobalOwner GLOBAL = new TokenOwner.GlobalOwner(new GlobalUserKey(111_111, 9));
	private static final TokenMinter SELF = new TokenMinter.Self();

	private final MutableClock clock = new MutableClock(NOW);
	private final InMemoryTokenStore.Tenant tenantStore = new InMemoryTokenStore.Tenant(TENANT);
	private final PlatformTokens<TokenOwner.TenantUserOwner> tenantTokens =
			PlatformTokens.forTenantUsers(tenantStore, new TokenGenerator(), clock);
	private final InMemoryTokenStore<TokenOwner.GlobalOwner> globalStore = new InMemoryTokenStore<>();
	private final PlatformTokens<TokenOwner.GlobalOwner> globalTokens =
			PlatformTokens.forGlobalUsers(globalStore, new TokenGenerator(), clock);

	@Test
	void mintStoresTheTokenUnderItsHashAndRecordsTheEvent() {
		MintedToken<TokenOwner.TenantUserOwner> minted = tenantTokens.mint(mint(ADA, "laptop", SELF));
		assertThat(minted.raw().reveal()).startsWith("b6p_t_");
		IssuedToken<TokenOwner.TenantUserOwner> token = minted.token();
		assertThat(token.owner()).isEqualTo(ADA);
		assertThat(token.alias().value()).isEqualTo("laptop");
		assertThat(token.scopes()).containsExactly(TokenScope.GQL_READ, TokenScope.MCP);
		assertThat(token.createdAt()).isEqualTo(NOW_MICROS);
		assertThat(tenantStore.findByHash(minted.raw().hash())).contains(token);
		assertThat(tenantStore.locks).containsExactly(ADA);
		assertThat(tenantStore.events).containsExactly(
				new TokenEvent(TokenEvent.Kind.MINT, token.id(), SELF, token.scopes(), NOW_MICROS));
	}

	@Test
	void globalFlowsMintB6pG() {
		assertThat(globalTokens.mint(mint(GLOBAL, "cli", SELF)).raw().reveal()).startsWith("b6p_g_");
		assertThat(globalTokens.kind()).isEqualTo(TokenKind.GLOBAL_USER);
		assertThat(globalTokens.mintPrefix()).isEqualTo(TokenPrefix.GLOBAL_USER);
		assertThat(tenantTokens.mintPrefix()).isEqualTo(TokenPrefix.TENANT_USER);
	}

	@Test
	void globalFlowsBuiltForTheLegacyPrefixMintB6ptAndFindIt() {
		PlatformTokens<TokenOwner.GlobalOwner> legacyTokens = PlatformTokens.forGlobalUsers(globalStore,
				new TokenGenerator(), clock, TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(legacyTokens.mintPrefix()).isEqualTo(TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(legacyTokens.kind()).isEqualTo(TokenKind.GLOBAL_USER);
		MintedToken<TokenOwner.GlobalOwner> minted = legacyTokens.mint(mint(GLOBAL, "cli", SELF));
		assertThat(minted.raw().reveal()).hasSize(53).matches("b6pt_[0-9a-f]{48}");
		assertThat(globalStore.findByHash(minted.raw().hash())).contains(minted.token());
		assertThat(globalStore.events).containsExactly(new TokenEvent(TokenEvent.Kind.MINT, minted.token().id(), SELF,
				minted.token().scopes(), NOW_MICROS));
		RawToken presented = RawToken.parse(minted.raw().reveal()).orElseThrow();
		assertThat(legacyTokens.findLive(presented)).map(IssuedToken::id).contains(minted.token().id());
		// Lookup does not depend on the mint prefix: the b6p_g_ flows find it too, and it finds theirs.
		assertThat(globalTokens.findLive(presented)).map(IssuedToken::id).contains(minted.token().id());
		MintedToken<TokenOwner.GlobalOwner> current = globalTokens.mint(mint(GLOBAL, "ci", SELF));
		assertThat(legacyTokens.findLive(current.raw())).map(IssuedToken::id).contains(current.token().id());
	}

	@Test
	void globalFlowsMintNoPrefixButTheirTwo() {
		assertThatThrownBy(() -> PlatformTokens.forGlobalUsers(globalStore, new TokenGenerator(), clock,
				TokenPrefix.TENANT_USER)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> PlatformTokens.forGlobalUsers(globalStore, new TokenGenerator(), clock,
				TokenPrefix.OAUTH_RESERVED)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void aRefusedMintWritesNothing() {
		refused(() -> tenantTokens.mint(MintRequest.of(ADA, "a", List.of("registry:read"), Optional.empty(), SELF)),
				TokenRefusal.SCOPE_NOT_ALLOWED);
		assertThat(tenantStore.rows).isEmpty();
		assertThat(tenantStore.events).isEmpty();
		assertThat(tenantStore.locks).isEmpty();
	}

	@Test
	void systemMintIsRefused() {
		refused(() -> tenantTokens.mint(mint(ADA, "a", new TokenMinter.System())), TokenRefusal.MINTER_NOT_ALLOWED);
		assertThat(tenantStore.rows).isEmpty();
	}

	@Test
	void aliasTakenIsRefusedExpiredTokensIncluded() {
		tenantStore.put(token(ADA, "laptop", NOW.minusSeconds(1)), hash(1));
		refused(() -> tenantTokens.mint(mint(ADA, " laptop ", SELF)), TokenRefusal.ALIAS_TAKEN);
		tenantTokens.mint(mint(BOB, "laptop", SELF));
	}

	@Test
	void theOwnerCapCountsLiveTokensOnly() {
		for (int i = 0; i < TokenLimits.OWNER_LIVE_LIMIT - 1; i++) {
			tenantStore.put(token(ADA, "t" + i, null), hash(i));
		}
		tenantStore.put(token(ADA, "expired", NOW.minusSeconds(1)), hash(900));
		tenantTokens.mint(mint(ADA, "fiftieth", SELF));
		refused(() -> tenantTokens.mint(mint(ADA, "fifty-first", SELF)), TokenRefusal.OWNER_LIMIT);
		tenantTokens.mint(mint(BOB, "other owner", SELF));
	}

	@Test
	void theOwnerCapHoldsForGlobalUsersToo() {
		for (int i = 0; i < TokenLimits.OWNER_LIVE_LIMIT; i++) {
			globalStore.put(new IssuedToken<>(UUID.randomUUID(), GLOBAL, new TokenAlias("t" + i), List.of(TokenScope.MCP),
					NOW, null, null), hash(i));
		}
		refused(() -> globalTokens.mint(mint(GLOBAL, "one more", SELF)), TokenRefusal.OWNER_LIMIT);
	}

	@Test
	void theTenantCapCountsEveryOwner() {
		for (int i = 0; i < TokenLimits.TENANT_LIVE_LIMIT; i++) {
			tenantStore.put(token(tenantUser(1000 + i), "t", null), hash(i));
		}
		refused(() -> tenantTokens.mint(mint(ADA, "laptop", SELF)), TokenRefusal.TENANT_LIMIT);
		assertThat(tenantStore.locks).containsExactly(ADA);
	}

	@Test
	void theTenantCapIgnoresExpiredTokens() {
		for (int i = 0; i < TokenLimits.TENANT_LIVE_LIMIT; i++) {
			tenantStore.put(token(tenantUser(1000 + i), "t", NOW.minusSeconds(1)), hash(i));
		}
		tenantTokens.mint(mint(ADA, "laptop", SELF));
	}

	@Test
	void aHashCollisionIsRefused() {
		SecureRandom zeros = new SecureRandom() {
			private static final long serialVersionUID = 1L;

			@Override
			public void nextBytes(byte[] bytes) {
				java.util.Arrays.fill(bytes, (byte) 0);
			}
		};
		PlatformTokens<TokenOwner.TenantUserOwner> fixed = PlatformTokens.forTenantUsers(tenantStore,
				new TokenGenerator(zeros), clock);
		fixed.mint(mint(ADA, "first", SELF));
		refused(() -> fixed.mint(mint(ADA, "second", SELF)), TokenRefusal.COLLISION);
		assertThat(tenantStore.rows).hasSize(1);
	}

	@Test
	void anOwnerOfAnotherTenantOrKindIsAProgrammingError() {
		TokenOwner.TenantUserOwner elsewhere = new TokenOwner.TenantUserOwner(new TenantKey(TenantKey.CLASSID, 8),
				new TenantUserKey(222_222, 42));
		assertThatThrownBy(() -> tenantTokens.mint(mint(elsewhere, "a", SELF)))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> tenantTokens.revoke(elsewhere, UUID.randomUUID(), SELF))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void revokeRecordsTheRevokerThenDeletes() {
		IssuedToken<TokenOwner.TenantUserOwner> token = tenantTokens.mint(mint(ADA, "laptop", SELF)).token();
		TokenMinter admin = new TokenMinter.OrgAdmin(new TenantUserKey(222_222, 1));
		clock.now = NOW.plusSeconds(5);
		assertThat(tenantTokens.revoke(ADA, token.id(), admin)).isTrue();
		assertThat(tenantStore.rows).isEmpty();
		assertThat(tenantStore.events).last().isEqualTo(new TokenEvent(TokenEvent.Kind.REVOKE, token.id(), admin,
				token.scopes(), NOW_MICROS.plusSeconds(5)));
	}

	@Test
	void systemMayRevoke() {
		IssuedToken<TokenOwner.TenantUserOwner> token = tenantTokens.mint(mint(ADA, "laptop", SELF)).token();
		assertThat(tenantTokens.revoke(ADA, token.id(), new TokenMinter.System())).isTrue();
		assertThat(tenantStore.events).last().extracting(TokenEvent::actor).isEqualTo(new TokenMinter.System());
	}

	@Test
	void revokingAnotherOwnersTokenOrAnUnknownIdWritesNothing() {
		IssuedToken<TokenOwner.TenantUserOwner> token = tenantTokens.mint(mint(ADA, "laptop", SELF)).token();
		int events = tenantStore.events.size();
		assertThat(tenantTokens.revoke(BOB, token.id(), SELF)).isFalse();
		assertThat(tenantTokens.revoke(ADA, UUID.randomUUID(), SELF)).isFalse();
		assertThat(tenantStore.rows).hasSize(1);
		assertThat(tenantStore.events).hasSize(events);
	}

	@Test
	void revokeAllRevokesEveryTokenOfTheOwnerExpiredIncluded() {
		tenantTokens.mint(mint(ADA, "a", SELF));
		tenantStore.put(token(ADA, "expired", NOW.minusSeconds(1)), hash(1));
		tenantTokens.mint(mint(BOB, "b", SELF));
		assertThat(tenantTokens.revokeAll(ADA, new TokenMinter.System())).isEqualTo(2);
		assertThat(tenantStore.rows.values()).extracting(row -> row.token().owner()).containsExactly(BOB);
		assertThat(tenantStore.events).filteredOn(event -> event.kind() == TokenEvent.Kind.REVOKE).hasSize(2);
	}

	@Test
	void findLiveFindsAndStampsAtMostOncePerWindow() {
		MintedToken<TokenOwner.TenantUserOwner> minted = tenantTokens.mint(mint(ADA, "laptop", SELF));
		assertThat(tenantTokens.findLive(minted.raw())).map(IssuedToken::id).contains(minted.token().id());
		assertThat(tenantStore.touched).hasSize(1);
		clock.now = NOW.plus(PlatformTokens.LAST_ACCESSED_REFRESH_AFTER).minusSeconds(1);
		tenantTokens.findLive(minted.raw());
		assertThat(tenantStore.touched).hasSize(1);
		clock.now = NOW.plus(PlatformTokens.LAST_ACCESSED_REFRESH_AFTER);
		tenantTokens.findLive(minted.raw());
		assertThat(tenantStore.touched).hasSize(2);
	}

	@Test
	void findLiveSkipsAnExpiredToken() {
		MintedToken<TokenOwner.TenantUserOwner> minted = tenantTokens.mint(MintRequest.of(ADA, "a", List.of("mcp"),
				Optional.of(NOW.plusSeconds(10)), SELF));
		clock.now = NOW.plusSeconds(10);
		assertThat(tenantTokens.findLive(minted.raw())).isEmpty();
		assertThat(tenantStore.touched).isEmpty();
	}

	@Test
	void findLiveNeverAsksTheOtherStore() {
		MintedToken<TokenOwner.GlobalOwner> global = globalTokens.mint(mint(GLOBAL, "cli", SELF));
		assertThat(tenantTokens.findLive(global.raw())).isEmpty();
		RawToken legacy = RawToken.parse("b6pt_ctv6130-fictional-token-never-real").orElseThrow();
		assertThat(tenantTokens.findLive(legacy)).isEmpty();
		MintedToken<TokenOwner.TenantUserOwner> tenant = tenantTokens.mint(mint(ADA, "laptop", SELF));
		assertThat(globalTokens.findLive(tenant.raw())).isEmpty();
	}

	@Test
	void aLegacyGlobalTokenIsFoundByTheGlobalFlows() {
		RawToken legacy = RawToken.parse("b6pt_ctv6130-fictional-token-never-real").orElseThrow();
		IssuedToken<TokenOwner.GlobalOwner> stored = globalStore.put(new IssuedToken<>(UUID.randomUUID(), GLOBAL,
				new TokenAlias("old"), List.of(TokenScope.MCP), NOW.minusSeconds(3600), null, null), legacy.hash());
		assertThat(globalTokens.findLive(legacy)).map(IssuedToken::id).contains(stored.id());
	}

	@Test
	void aMintEventByTheSystemCannotBeBuilt() {
		refused(() -> new TokenEvent(TokenEvent.Kind.MINT, UUID.randomUUID(), new TokenMinter.System(),
				List.of(TokenScope.MCP), NOW), TokenRefusal.MINTER_NOT_ALLOWED);
		new TokenEvent(TokenEvent.Kind.REVOKE, UUID.randomUUID(), new TokenMinter.System(), List.of(TokenScope.MCP), NOW);
	}

	private static TokenOwner.TenantUserOwner tenantUser(long seqnum) {
		return new TokenOwner.TenantUserOwner(TENANT, new TenantUserKey(222_222, seqnum));
	}

	private static <O extends TokenOwner> MintRequest<O> mint(O owner, String alias, TokenMinter minter) {
		return MintRequest.of(owner, alias, List.of("mcp", "gql:read"), Optional.empty(), minter);
	}

	private static IssuedToken<TokenOwner.TenantUserOwner> token(TokenOwner.TenantUserOwner owner, String alias,
			Instant expiresAt) {
		return new IssuedToken<>(UUID.randomUUID(), owner, new TokenAlias(alias), List.of(TokenScope.MCP),
				NOW.minusSeconds(60), expiresAt, null);
	}

	private static TokenHash hash(int i) {
		return new TokenHash(String.format("%0128x", i));
	}

	/** A clock the test moves. */
	private static final class MutableClock extends Clock {

		Instant now;

		MutableClock(Instant now) {
			this.now = now;
		}

		@Override
		public ZoneOffset getZone() {
			return ZoneOffset.UTC;
		}

		@Override
		public Clock withZone(java.time.ZoneId zone) {
			return this;
		}

		@Override
		public Instant instant() {
			return now;
		}
	}
}
