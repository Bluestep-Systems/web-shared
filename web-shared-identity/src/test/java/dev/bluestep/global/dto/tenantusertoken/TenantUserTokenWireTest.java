package dev.bluestep.global.dto.tenantusertoken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * 6.28.0: the tenant-user token routes' shapes: their wire keys, the minter's kinds (6.29.0: and the system revoker,
 * never a minter), the raw token's redaction, and
 * the refusal's forward binding. Strict on unknown properties, so a derived accessor leaking onto the wire fails.
 */
@DisplayName("6.28.0 and 6.29.0 tenant-user token shapes")
class TenantUserTokenWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
			.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	private static final TenantKey TENANT = new TenantKey(TenantKey.CLASSID, 137_803L);

	private static final TenantUserKey OWNER = new TenantUserKey(222_222L, 4_711L);

	private static final UUID ID = UUID.fromString("0b6f1c2e-6a57-4d0e-9a51-3f1f9a2b7c11");

	private static Set<String> violatedPaths(Object bean) {
		return VALIDATOR.validate(bean).stream()
				.map(ConstraintViolation::getPropertyPath)
				.map(Object::toString)
				.collect(Collectors.toUnmodifiableSet());
	}

	private static TenantUserTokenResponse listed(TokenMinter minter) {
		return new TenantUserTokenResponse(ID, TENANT, OWNER, "ci", List.of("gql:read", "uploads:write"), minter,
				Instant.parse("2026-12-04T10:00:00Z"), null, Instant.parse("2026-12-04T11:00:00Z"));
	}

	@Test
	void everyMinterKindRoundTrips() throws JacksonException {
		List<TokenMinter> minters = List.of(new TokenMinter.Self(),
				new TokenMinter.OrgAdmin(new TenantUserKey(222_222L, 12L)),
				new TokenMinter.GlobalAdmin(new GlobalUserKey(222_222L, -42L)), new TokenMinter.System());
		List<String> kinds = List.of("self", "org-admin", "global-admin", "system");
		for (int i = 0; i < minters.size(); i++) {
			String wire = JSON.writeValueAsString(minters.get(i));
			assertEquals(kinds.get(i), JSON.readTree(wire).get("kind").asString(), wire);
			assertEquals(minters.get(i), JSON.readValue(wire, TokenMinter.class));
		}
		assertEquals(Set.of("kind"), Set.copyOf(JSON.readTree(JSON.writeValueAsString(new TokenMinter.Self()))
				.propertyNames()));
	}

	@Test
	void theSystemRevokerCarriesOnlyItsKind() throws JacksonException {
		assertEquals("{\"kind\":\"system\"}", JSON.writeValueAsString(new TokenMinter.System()));
		assertEquals(new TokenMinter.System(), JSON.readValue("{\"kind\":\"system\"}", TokenMinter.class));
	}

	@Test
	void aMintRequestNamingTheSystemFailsValidationAndAPersonPasses() throws JacksonException {
		CreateTenantUserTokenRequest bySystem = JSON.readValue("""
				{"tenant":{"classid":111111,"seqnum":137803},"user":{"classid":222222,"seqnum":4711},
				 "alias":"ci","scopes":["gql:read"],"minter":{"kind":"system"}}
				""", CreateTenantUserTokenRequest.class);
		assertEquals(Set.of("minterAPerson"), violatedPaths(bySystem));
		for (TokenMinter person : List.of(new TokenMinter.Self(), new TokenMinter.OrgAdmin(new TenantUserKey(222_222L, 12L)),
				new TokenMinter.GlobalAdmin(new GlobalUserKey(222_222L, -42L)))) {
			assertEquals(Set.of(), violatedPaths(new CreateTenantUserTokenRequest(TENANT, OWNER, "ci", List.of("gql:read"),
					null, person)), person.toString());
		}
		assertEquals(Set.of("minter"), violatedPaths(JSON.readValue("""
				{"tenant":{"classid":111111,"seqnum":137803},"user":{"classid":222222,"seqnum":4711}}
				""", CreateTenantUserTokenRequest.class)));
	}

	@Test
	void anUnknownMinterKindFailsBinding() {
		assertThrows(JacksonException.class, () -> JSON.readValue("{\"kind\":\"robot\"}", TokenMinter.class));
	}

	@Test
	void theMintRequestRoundTripsWithItsKeys() throws JacksonException {
		CreateTenantUserTokenRequest request = new CreateTenantUserTokenRequest(TENANT, OWNER, "ci",
				List.of("gql:read"), Instant.parse("2027-01-31T00:00:00Z"),
				new TokenMinter.OrgAdmin(new TenantUserKey(222_222L, 12L)));
		JsonNode tree = JSON.readTree(JSON.writeValueAsString(request));
		assertEquals(Set.of("tenant", "user", "alias", "scopes", "expiresAt", "minter"),
				Set.copyOf(tree.propertyNames()));
		assertEquals(request, JSON.readValue(JSON.writeValueAsString(request), CreateTenantUserTokenRequest.class));
	}

	@Test
	void aMintRequestWithNoAliasNoScopesAndNoExpiryReadsAsEmptyAndNever() throws JacksonException {
		CreateTenantUserTokenRequest read = JSON.readValue("""
				{"tenant":{"classid":111111,"seqnum":137803},"user":{"classid":222222,"seqnum":4711},
				 "minter":{"kind":"self"}}
				""", CreateTenantUserTokenRequest.class);
		assertEquals("", read.alias());
		assertEquals(List.of(), read.scopes());
		assertTrue(read.optExpiresAt().isEmpty());
		assertEquals(new TokenMinter.Self(), read.minter());
	}

	@Test
	void aListedTokenRoundTripsWithoutAHash() throws JacksonException {
		TenantUserTokensResponse list = new TenantUserTokensResponse(List.of(listed(new TokenMinter.Self())));
		JsonNode token = JSON.readTree(JSON.writeValueAsString(list)).get("tokens").get(0);
		assertEquals(Set.of("id", "tenant", "user", "alias", "scopes", "minter", "createdAt", "expiresAt",
				"lastUsedAt"), Set.copyOf(token.propertyNames()));
		assertEquals(list, JSON.readValue(JSON.writeValueAsString(list), TenantUserTokensResponse.class));
	}

	@Test
	void aListedTokenKeepsAScopeFromANewerReleaseAsAString() throws JacksonException {
		TenantUserTokenResponse read = JSON.readValue("""
				{"id":"0b6f1c2e-6a57-4d0e-9a51-3f1f9a2b7c11","tenant":{"classid":111111,"seqnum":137803},
				 "user":{"classid":222222,"seqnum":4711},"alias":"ci","scopes":["future:read","mcp"],
				 "minter":{"kind":"self"},"createdAt":"2026-12-04T10:00:00Z"}
				""", TenantUserTokenResponse.class);
		assertEquals(List.of("future:read", "mcp"), read.scopes());
		assertTrue(read.optExpiresAt().isEmpty());
		assertTrue(read.optLastUsedAt().isEmpty());
	}

	@Test
	void anOmittedTokenListIsEmpty() throws JacksonException {
		assertEquals(List.of(), JSON.readValue("{}", TenantUserTokensResponse.class).tokens());
	}

	@Test
	void theMintedTokenRoundTripsAndNeverPrintsTheRawToken() throws JacksonException {
		CreatedTenantUserToken created = new CreatedTenantUserToken("b6pt_plaintext-secret",
				listed(new TokenMinter.GlobalAdmin(new GlobalUserKey(222_222L, -42L))));
		assertEquals(Set.of("rawToken", "token"),
				Set.copyOf(JSON.readTree(JSON.writeValueAsString(created)).propertyNames()));
		assertEquals(created, JSON.readValue(JSON.writeValueAsString(created), CreatedTenantUserToken.class));
		ToStringRedaction.assertRedacts(created, "rawToken", "b6pt_plaintext-secret");
		assertTrue(created.toString().contains("alias=ci"), created.toString());
	}

	@Test
	void everyRefusalReasonRoundTripsAndANewerOneBindsUnknown() throws JacksonException {
		for (TenantUserTokenRefusal.Reason reason : TenantUserTokenRefusal.Reason.values()) {
			TenantUserTokenRefusal refusal = new TenantUserTokenRefusal(reason, null, "No.");
			assertEquals(refusal, JSON.readValue(JSON.writeValueAsString(refusal), TenantUserTokenRefusal.class));
		}
		TenantUserTokenRefusal newer = JSON.readValue("""
				{"reason":"SOMETHING_LATER","scope":"kb:manage","message":"No."}
				""", TenantUserTokenRefusal.class);
		assertEquals(TenantUserTokenRefusal.Reason.UNKNOWN, newer.reason());
		assertEquals("kb:manage", newer.optScope().orElseThrow());
		assertEquals(TenantUserTokenRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"1\"}", TenantUserTokenRefusal.class).reason());
		TenantUserTokenRefusal empty = JSON.readValue("{}", TenantUserTokenRefusal.class);
		assertEquals(TenantUserTokenRefusal.Reason.UNKNOWN, empty.reason());
		assertEquals("", empty.message());
	}
}
