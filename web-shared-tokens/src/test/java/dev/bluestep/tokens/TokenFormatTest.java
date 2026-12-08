package dev.bluestep.tokens;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import dev.bluestep.global.dto.accesstoken.TokenHasher;

/** The minted format, the prefix routing and the hash's compatibility with what web-global has always stored. */
class TokenFormatTest {

	/** A raw token from web-global's ContractV6130IntegrationTest, and its SHA-512 as computed by sha512sum. */
	private static final String LEGACY_RAW = "b6pt_ctv6130-fictional-token-never-real";
	private static final String LEGACY_HASH = "59f692ef72f76744973444b0869cfa4af937ea936618020a0cf019699750106b"
			+ "1582d24449919567a9230ad1f753c5cf25bbf02d0d4b8d491ed32172aeed1cc0";
	/** A minted-shape legacy token (24 bytes 00..17 as hex) and its sha512sum. */
	private static final String MINTED_RAW = "b6pt_000102030405060708090a0b0c0d0e0f1011121314151617";
	private static final String MINTED_HASH = "0a984b9728cc2a0dca060b164dd15bf84b829bf3da337c88344e80e108310598"
			+ "1513ad4f614a8a5e3de4fe9e0ffdb44b8ce2a3a77855968896367f78284a1a82";

	private final TokenGenerator generator = new TokenGenerator();

	@Test
	void legacyHashesStillMatch() {
		assertThat(RawToken.parse(LEGACY_RAW).orElseThrow().hash().hex()).isEqualTo(LEGACY_HASH);
		assertThat(RawToken.parse(MINTED_RAW).orElseThrow().hash().hex()).isEqualTo(MINTED_HASH);
	}

	@Test
	void hashIsTheIdentityGroupsDefinitionOverTheWholeToken() {
		RawToken raw = generator.generate(TokenKind.TENANT_USER);
		assertThat(raw.hash().hex()).isEqualTo(TokenHasher.sha512Hex(raw.reveal()));
		assertThat(raw.hash()).isEqualTo(raw.hash());
	}

	@Test
	void hashRefusesAnythingButLowercaseHex() {
		assertThatThrownBy(() -> new TokenHash(LEGACY_RAW)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new TokenHash(LEGACY_HASH.toUpperCase())).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new TokenHash(LEGACY_HASH.substring(1))).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void globalUsersTokensAreMintedB6pG() {
		RawToken raw = generator.generate(TokenKind.GLOBAL_USER);
		assertThat(raw.reveal()).hasSize(54).matches("b6p_g_[0-9a-f]{48}");
		assertThat(raw.prefix()).isEqualTo(TokenPrefix.GLOBAL_USER);
		assertThat(raw.kind()).isEqualTo(TokenKind.GLOBAL_USER);
	}

	@Test
	void tenantUsersTokensAreMintedB6pT() {
		RawToken raw = generator.generate(TokenKind.TENANT_USER);
		assertThat(raw.reveal()).hasSize(54).matches("b6p_t_[0-9a-f]{48}");
		assertThat(raw.prefix()).isEqualTo(TokenPrefix.TENANT_USER);
		assertThat(raw.kind()).isEqualTo(TokenKind.TENANT_USER);
	}

	@Test
	void legacyMintHasWebGlobalsPre631Shape() {
		RawToken raw = generator.generate(TokenKind.GLOBAL_USER, TokenPrefix.LEGACY_GLOBAL_USER);
		// web-global's TokenGenerator before 6.31.0: "b6pt_" (5) + 24 random bytes as lowercase hex (48) = 53.
		assertThat(raw.reveal()).hasSize(53).matches("b6pt_[0-9a-f]{48}");
		assertThat(raw.prefix()).isEqualTo(TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(raw.kind()).isEqualTo(TokenKind.GLOBAL_USER);
		assertThat(raw.hash().hex()).isEqualTo(TokenHasher.sha512Hex(raw.reveal()));
		RawToken parsed = RawToken.parse(raw.reveal()).orElseThrow();
		assertThat(parsed.kind()).isEqualTo(TokenKind.GLOBAL_USER);
		assertThat(parsed.prefix()).isEqualTo(TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(parsed.hash()).isEqualTo(raw.hash());
	}

	@Test
	void legacyMintOfKnownBytesIsThePinnedLegacyTokenAndHash() {
		TokenGenerator counting = new TokenGenerator(new SecureRandom() {
			@Override
			public void nextBytes(byte[] bytes) {
				for (int i = 0; i < bytes.length; i++) {
					bytes[i] = (byte) i;
				}
			}
		});
		RawToken raw = counting.generate(TokenKind.GLOBAL_USER, TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(raw.reveal()).isEqualTo(MINTED_RAW);
		assertThat(raw.hash().hex()).isEqualTo(MINTED_HASH);
	}

	@Test
	void aPrefixThatRoutesElsewhereIsNeverMinted() {
		assertThatThrownBy(() -> generator.generate(TokenKind.TENANT_USER, TokenPrefix.LEGACY_GLOBAL_USER))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> generator.generate(TokenKind.GLOBAL_USER, TokenPrefix.TENANT_USER))
				.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> generator.generate(TokenKind.GLOBAL_USER, TokenPrefix.OAUTH_RESERVED))
				.isInstanceOf(IllegalArgumentException.class);
	}

	/** By default, that is: global flows mint the legacy prefix only when built to (see PlatformTokensTest). */
	@ParameterizedTest
	@EnumSource(TokenKind.class)
	void nothingMintsTheLegacyOrReservedPrefix(TokenKind kind) {
		assertThat(kind.mintPrefix()).isNotIn(TokenPrefix.LEGACY_GLOBAL_USER, TokenPrefix.OAUTH_RESERVED);
	}

	@Test
	void generatedTokensAreUnique() {
		Set<String> seen = new HashSet<>();
		for (int i = 0; i < 1000; i++) {
			assertThat(seen.add(generator.generate(TokenKind.TENANT_USER).reveal())).isTrue();
		}
	}

	@Test
	void b6pTRoutesToTheTenantStore() {
		RawToken raw = RawToken.parse("b6p_t_abc").orElseThrow();
		assertThat(raw.prefix()).isEqualTo(TokenPrefix.TENANT_USER);
		assertThat(raw.kind()).isEqualTo(TokenKind.TENANT_USER);
	}

	@Test
	void b6pGRoutesToTheGlobalStore() {
		RawToken raw = RawToken.parse("b6p_g_abc").orElseThrow();
		assertThat(raw.prefix()).isEqualTo(TokenPrefix.GLOBAL_USER);
		assertThat(raw.kind()).isEqualTo(TokenKind.GLOBAL_USER);
	}

	@Test
	void legacyB6ptRoutesToTheGlobalStore() {
		RawToken raw = RawToken.parse("b6pt_abc").orElseThrow();
		assertThat(raw.prefix()).isEqualTo(TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(raw.kind()).isEqualTo(TokenKind.GLOBAL_USER);
	}

	@Test
	void reservedOauthPrefixRoutesNowhere() {
		assertThat(TokenPrefix.of("b6p_o_abc")).contains(TokenPrefix.OAUTH_RESERVED);
		assertThat(TokenPrefix.OAUTH_RESERVED.route()).isEmpty();
		assertThat(RawToken.parse("b6p_o_abc")).isEmpty();
	}

	@Test
	void unknownPrefixIsNoPlatformToken() {
		assertThat(TokenPrefix.of("ghp_abc")).isEmpty();
		assertThat(RawToken.parse("ghp_abc")).isEmpty();
		assertThat(RawToken.parse("B6P_T_abc")).isEmpty();
		assertThat(RawToken.parse("b6p_x_abc")).isEmpty();
		assertThat(RawToken.parse("b6p_abc")).isEmpty();
		assertThat(RawToken.parse("")).isEmpty();
	}

	@Test
	void aBarePrefixIsNoToken() {
		for (TokenPrefix prefix : TokenPrefix.values()) {
			assertThat(RawToken.parse(prefix.text())).as(prefix.text()).isEmpty();
		}
	}

	@Test
	void noPrefixIsAPrefixOfAnother() {
		for (TokenPrefix a : TokenPrefix.values()) {
			for (TokenPrefix b : TokenPrefix.values()) {
				if (a != b) {
					assertThat(b.text()).as(a + " vs " + b).doesNotStartWith(a.text());
				}
			}
		}
		// The pair the ruling named: neither of the two "t" prefixes resolves as the other.
		assertThat(TokenPrefix.of("b6pt_x")).contains(TokenPrefix.LEGACY_GLOBAL_USER);
		assertThat(TokenPrefix.of("b6p_t_x")).contains(TokenPrefix.TENANT_USER);
	}

	@Test
	void toStringNeverShowsTheSecret() {
		RawToken raw = generator.generate(TokenKind.GLOBAL_USER);
		assertThat(raw.toString()).doesNotContain(raw.reveal().substring(6)).contains("b6p_g_");
	}
}
