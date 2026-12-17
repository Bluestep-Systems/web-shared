package dev.bluestep.global.dto.accesstoken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * 6.28.0: the tenant-host scopes and their audiences, the token owner, and the tenant-host lookup's answer.
 * Strict on unknown properties, so a derived accessor leaking onto the wire fails the round trip.
 */
@DisplayName("6.28.0 token scopes and the tenant-host lookup")
class TenantHostTokenWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final TenantKey TENANT = new TenantKey(TenantKey.CLASSID, 137_803L);

	private static final UUID ID = UUID.fromString("0b6f1c2e-6a57-4d0e-9a51-3f1f9a2b7c11");

	@Test
	void theNewScopesHaveTheDesignsSpellings() {
		assertEquals("gql:read", TokenScope.GQL_READ.wire());
		assertEquals("gql:write", TokenScope.GQL_WRITE.wire());
		assertEquals("endpoints:call", TokenScope.ENDPOINTS_CALL.wire());
		assertEquals("uploads:write", TokenScope.UPLOADS_WRITE.wire());
		assertEquals("emails:read", TokenScope.EMAILS_READ.wire());
		assertEquals("emails:write", TokenScope.EMAILS_WRITE.wire());
		assertEquals("git:read", TokenScope.GIT_READ.wire());
		assertEquals("git:push", TokenScope.GIT_PUSH.wire());
		assertEquals("feedback:read", TokenScope.FEEDBACK_READ.wire());
		assertEquals("feedback:write", TokenScope.FEEDBACK_WRITE.wire());
		assertEquals("script-history:read", TokenScope.SCRIPT_HISTORY_READ.wire());
		assertEquals("secrets:read", TokenScope.SECRETS_READ.wire());
		assertEquals("secrets:write", TokenScope.SECRETS_WRITE.wire());
	}

	/** The values before 6.28.0 keep their order: My Account lists mintable scopes in declaration order. */
	@Test
	void theOlderValuesKeepTheirDeclarationOrder() {
		List<String> first = Arrays.stream(TokenScope.values()).limit(9).map(TokenScope::wire).toList();
		assertEquals(List.of("mcp", "kb:read", "kb:push", "kb:rewrite", "registry:read", "registry:push",
				"tokens:self", "kb:manage", "kb:purge"), first);
	}

	@Test
	void theGatewayOnlyScopesAreGlobalOnlyAndEveryOtherIsForBoth() {
		Set<TokenScope> globalOnly = EnumSet.of(TokenScope.REGISTRY_READ, TokenScope.REGISTRY_PUSH,
				TokenScope.TOKENS_SELF, TokenScope.KB_REWRITE, TokenScope.KB_MANAGE, TokenScope.KB_PURGE);
		for (TokenScope scope : TokenScope.values()) {
			TokenAudience expected = globalOnly.contains(scope) ? TokenAudience.GLOBAL_ONLY : TokenAudience.BOTH;
			assertEquals(expected, scope.audience(), scope.wire());
			assertEquals(expected == TokenAudience.BOTH, scope.audience().tenantUsable(), scope.wire());
		}
		assertEquals(Set.of("mcp", "kb:read", "kb:push", "gql:read", "gql:write", "endpoints:call", "uploads:write",
				"emails:read", "emails:write", "git:read", "git:push", "feedback:read", "feedback:write",
				"script-history:read", "secrets:read", "secrets:write"),
				Arrays.stream(TokenScope.values()).filter(s -> s.audience().tenantUsable()).map(TokenScope::wire)
						.collect(Collectors.toSet()));
	}

	@Test
	void anUnknownSpellingGrantsNothing() {
		assertEquals(Set.of(TokenScope.GQL_READ, TokenScope.MCP),
				TokenScope.knownOf(List.of("gql:read", "future:read", "vicarious", "GQL:READ", "mcp", "gql:read")));
		assertEquals(Set.of(), TokenScope.knownOf(List.of("future:read", "gql:admin")));
		assertThrows(UnsupportedOperationException.class, () -> TokenScope.knownOf(List.of("mcp")).clear());
	}

	@Test
	void aGlobalOwnersAnswerRoundTrips() throws JacksonException {
		TenantHostTokenResponse answer = new TenantHostTokenResponse(
				new TokenOwner.GlobalOwner(new GlobalUserKey(222_222L, -42L)), ID, "laptop", List.of("mcp"), null);

		JsonNode tree = JSON.readTree(JSON.writeValueAsString(answer));
		assertEquals(Set.of("owner", "id", "alias", "scopes", "expiresAt"), fieldNames(tree));
		assertEquals("global-user", tree.get("owner").get("kind").asString());
		assertEquals(-42L, tree.get("owner").get("user").get("seqnum").asLong());
		assertEquals(answer, JSON.readValue(JSON.writeValueAsString(answer), TenantHostTokenResponse.class));
	}

	@Test
	void aTenantUsersAnswerRoundTrips() throws JacksonException {
		TenantHostTokenResponse answer = new TenantHostTokenResponse(
				new TokenOwner.TenantUserOwner(TENANT, new TenantUserKey(222_222L, 4_711L)), ID, "ci",
				List.of("gql:read", "uploads:write"), Instant.parse("2027-01-31T00:00:00Z"));

		JsonNode owner = JSON.readTree(JSON.writeValueAsString(answer)).get("owner");
		assertEquals(Set.of("kind", "tenant", "user"), fieldNames(owner));
		assertEquals("tenant-user", owner.get("kind").asString());
		assertEquals(137_803L, owner.get("tenant").get("seqnum").asLong());
		assertEquals(4_711L, owner.get("user").get("seqnum").asLong());
		TenantHostTokenResponse read = JSON.readValue(JSON.writeValueAsString(answer), TenantHostTokenResponse.class);
		assertEquals(answer, read);
		assertEquals(Set.of(TokenScope.GQL_READ, TokenScope.UPLOADS_WRITE), read.knownScopes());
	}

	/** A scope from a newer release binds as a string and grants nothing; it never fails the answer. */
	@Test
	void anAnswerWithAScopeFromANewerReleaseBindsAndGrantsOnlyWhatItKnows() throws JacksonException {
		String wire = """
				{"owner":{"kind":"tenant-user","tenant":{"classid":111111,"seqnum":137803},
				 "user":{"classid":222222,"seqnum":4711}},
				 "id":"0b6f1c2e-6a57-4d0e-9a51-3f1f9a2b7c11","alias":"ci",
				 "scopes":["future:read","gql:read"],"expiresAt":null}
				""";
		TenantHostTokenResponse read = JSON.readValue(wire, TenantHostTokenResponse.class);
		assertEquals(List.of("future:read", "gql:read"), read.scopes());
		assertEquals(Set.of(TokenScope.GQL_READ), read.knownScopes());
		assertTrue(read.optExpiresAt().isEmpty());
	}

	@Test
	void anOmittedScopeListIsEmpty() throws JacksonException {
		String wire = """
				{"owner":{"kind":"global-user","user":{"classid":222222,"seqnum":-42}},
				 "id":"0b6f1c2e-6a57-4d0e-9a51-3f1f9a2b7c11","alias":"x"}
				""";
		assertEquals(List.of(), JSON.readValue(wire, TenantHostTokenResponse.class).scopes());
	}

	/** An owner kind this release cannot key authenticates nobody: the answer does not bind. */
	@Test
	void anUnknownOwnerKindFailsBinding() {
		String wire = """
				{"owner":{"kind":"service-account","name":"x"},
				 "id":"0b6f1c2e-6a57-4d0e-9a51-3f1f9a2b7c11","alias":"x","scopes":["mcp"]}
				""";
		assertThrows(JacksonException.class, () -> JSON.readValue(wire, TenantHostTokenResponse.class));
	}

	/** The pre-6.28.0 check answer still binds a new scope spelling as a plain string. */
	@Test
	void theTokenCheckAnswerCarriesANewScopeAsAString() throws JacksonException {
		TokenCheckResponse read = JSON.readValue("""
				{"user":{"classid":222222,"seqnum":-42},"scopes":["gql:write","future:read"]}
				""", TokenCheckResponse.class);
		assertEquals(List.of("gql:write", "future:read"), read.scopes());
		assertEquals(Set.of(TokenScope.GQL_WRITE), TokenScope.knownOf(read.scopes()));
	}

	@Test
	void anOwnerPrintsItsKeysAndNothingElse() {
		String printed = new TenantHostTokenResponse(
				new TokenOwner.TenantUserOwner(TENANT, new TenantUserKey(222_222L, 4_711L)), ID, "ci", List.of(),
				null).toString();
		assertTrue(printed.contains("111111:137803"), printed);
		assertTrue(printed.contains("222222:4711"), printed);
		assertFalse(printed.contains("b6pt_"), printed);
	}

	private static Set<String> fieldNames(JsonNode node) {
		return Set.copyOf(node.propertyNames());
	}
}
