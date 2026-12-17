package dev.bluestep.global.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import dev.bluestep.global.dto.accesstoken.TokenCheckResponse;
import dev.bluestep.global.dto.accesstoken.TokenScope;
import dev.bluestep.global.dto.globaluserrecord.GlobalUserAccessResponse;
import dev.bluestep.global.dto.globaluserrecord.GlobalUserRecordResponse;
import dev.bluestep.global.dto.globaluserrecord.UntenantedAuthenticationOutcome;
import dev.bluestep.global.dto.globaluserrecord.UntenantedAuthenticationRequest;
import dev.bluestep.global.dto.globaluserrecord.UntenantedAuthenticationResponse;
import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;
import dev.bluestep.global.dto.globaluserrecord.LinkedAccountLookupRequest;
import dev.bluestep.global.dto.globaluserrecord.UntenantedLinkedAccountLookupRequest;
import dev.bluestep.global.dto.globaluserrecord.UntenantedUsernameLookupRequest;
import dev.bluestep.global.dto.historymanager.HistoryManagerGrantRefusal;
import dev.bluestep.global.dto.historymanager.HistoryManagerGrantRequest;
import dev.bluestep.global.dto.historymanager.HistoryManagerGrantResponse;
import dev.bluestep.global.dto.historymanager.HistoryManagerGrantsResponse;
import dev.bluestep.global.dto.historymanager.HistoryManagerRevokeRequest;
import dev.bluestep.global.dto.tenant.TenantActor;
import dev.bluestep.global.dto.tenant.TenantKey;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.TenantUserKey;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

/**
 * The 6.4.0 shapes: token scopes and the check's answer, the tenant-less sign-in, the access facts, and the
 * history-manager grants.
 */
@DisplayName("6.4.0 gateway shapes")
class GatewayContractWireTest {

	private static final String CANDIDATE = "s3cret-candidate";

	private static final ObjectMapper JACKSON3 = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final Validator VALIDATOR = validator();

	private static Validator validator() {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator())
				.buildValidatorFactory()) {
			return factory.getValidator();
		}
	}

	private static Set<String> violatedPaths(Object bean) {
		return VALIDATOR.validate(bean).stream()
				.map(ConstraintViolation::getPropertyPath)
				.map(Object::toString)
				.collect(Collectors.toUnmodifiableSet());
	}

	private static GlobalUserRecordResponse account() {
		return new GlobalUserRecordResponse(new GlobalUserKey(222_222L, -7L), "Ada", "Example", "ada", null, null,
				true, false, null, null, false, null, List.of(), 3L);
	}

	@Test
	void everyScopeRoundTripsThroughItsWireSpelling() {
		for (TokenScope scope : TokenScope.values()) {
			assertEquals(Optional.of(scope), TokenScope.fromWire(scope.wire()));
		}
		assertEquals("kb:read", TokenScope.KB_READ.wire());
		assertEquals("tokens:self", TokenScope.TOKENS_SELF.wire());
		assertEquals("kb:rewrite", TokenScope.KB_REWRITE.wire());
		assertEquals("kb:manage", TokenScope.KB_MANAGE.wire());
		assertEquals("kb:purge", TokenScope.KB_PURGE.wire());
	}

	/** 6.8.0: the two management scopes parse exactly, and neither is the other or kb:rewrite. */
	@Test
	void theManagementScopesParseExactly() {
		assertEquals(Optional.of(TokenScope.KB_MANAGE), TokenScope.fromWire("kb:manage"));
		assertEquals(Optional.of(TokenScope.KB_PURGE), TokenScope.fromWire("kb:purge"));
		assertEquals(Optional.empty(), TokenScope.fromWire("KB:MANAGE"));
		assertEquals(Optional.empty(), TokenScope.fromWire("kb:purge "));
		assertEquals(Optional.empty(), TokenScope.fromWire("kb:delete"));
	}

	@Test
	void theRewriteScopeParsesExactlyAndNothingNearItDoes() {
		assertEquals(Optional.of(TokenScope.KB_REWRITE), TokenScope.fromWire("kb:rewrite"));
		assertEquals(Optional.empty(), TokenScope.fromWire("KB:REWRITE"));
		assertEquals(Optional.empty(), TokenScope.fromWire("kb:rewrite "));
		assertEquals(Optional.empty(), TokenScope.fromWire("kb:force"));
		assertEquals(Optional.empty(), TokenScope.fromWire("kb:*"));
		assertEquals(Set.of("mcp", "kb:read", "kb:push", "kb:rewrite", "registry:read", "registry:push", "tokens:self",
				"kb:manage", "kb:purge", "gql:read", "gql:write", "endpoints:call", "uploads:write", "emails:read",
				"emails:write", "git:read", "git:push", "feedback:read", "feedback:write", "script-history:read",
				"secrets:read", "secrets:write"),
				Arrays.stream(TokenScope.values()).map(TokenScope::wire).collect(Collectors.toSet()));
	}

	/** Ruling 2026-11-09 "WS review 1": an older reader grants an unknown namespaced scope nothing, never mcp. */
	@Test
	void everyScopeAfterMcpIsNamespaced() {
		for (TokenScope scope : TokenScope.values()) {
			if (scope != TokenScope.MCP) {
				assertTrue(scope.wire().contains(":"), scope + " must be <namespace>:<action>, got " + scope.wire());
			}
		}
		assertFalse(TokenScope.MCP.wire().contains(":"));
	}

	@Test
	void aSpellingOutsideTheVocabularyNamesNothing() {
		assertEquals(Optional.empty(), TokenScope.fromWire("vicarious"));
		assertEquals(Optional.empty(), TokenScope.fromWire("KB:READ"));
		assertEquals(Optional.empty(), TokenScope.fromWire(""));
	}

	@Test
	void theTokenCheckAnswerRoundTripsWithItsTwoKeys() {
		TokenCheckResponse response = new TokenCheckResponse(new GlobalUserKey(222_222L, -42L),
				List.of("kb:read", "registry:read"));
		JsonNode tree = JACKSON3.valueToTree(response);
		assertEquals(Set.of("user", "scopes"), Set.copyOf(tree.propertyNames()));
		assertEquals(response, JACKSON3.readValue(JACKSON3.writeValueAsString(response), TokenCheckResponse.class));
	}

	@Test
	void anOmittedScopesArrayMeansNoScopesAndAnUnknownOneBinds() {
		TokenCheckResponse bare = JACKSON3.readValue("{\"user\":{\"classid\":222222,\"seqnum\":-42}}",
				TokenCheckResponse.class);
		assertEquals(List.of(), bare.scopes());
		TokenCheckResponse newer = JACKSON3.readValue(
				"{\"user\":{\"classid\":222222,\"seqnum\":-42},\"scopes\":[\"mcp\",\"from-the-future\"]}",
				TokenCheckResponse.class);
		assertEquals(List.of("mcp", "from-the-future"), newer.scopes());
	}

	@Test
	void theUntenantedRequestsAreBoundedAndTheCandidateIsNeverPrinted() {
		assertEquals(Set.of(), violatedPaths(new UntenantedUsernameLookupRequest("ada")));
		assertEquals(Set.of("username"), violatedPaths(new UntenantedUsernameLookupRequest(" ")));
		assertEquals(Set.of("username"), violatedPaths(new UntenantedUsernameLookupRequest("u".repeat(51))));
		assertEquals(Set.of(), violatedPaths(new UntenantedAuthenticationRequest("u".repeat(50), CANDIDATE)));
		assertEquals(Set.of("candidate"), violatedPaths(new UntenantedAuthenticationRequest("ada", "")));
		assertEquals(Set.of(), violatedPaths(new UntenantedAuthenticationRequest("ada", "   ")));
		UntenantedAuthenticationRequest request = new UntenantedAuthenticationRequest("ada", CANDIDATE);
		assertFalse(request.toString().contains(CANDIDATE), request.toString());
		assertTrue(request.toString().contains("ada"));
		assertEquals(Set.of("username", "candidate"),
				Set.copyOf(JACKSON3.valueToTree(request).propertyNames()));
	}

	@Test
	void theUntenantedLinkedAccountLookupIsTheIdentityAlone() {
		UntenantedLinkedAccountLookupRequest request = new UntenantedLinkedAccountLookupRequest(
				new LinkedAccount("https://login.microsoftonline.com/72f988bf-86f1-41af-91ab-2d7cd011db47/v2.0", "pairwise"));
		assertEquals(Set.of(), violatedPaths(request));
		assertEquals(Set.of("linkedAccount"), Set.copyOf(JACKSON3.valueToTree(request).propertyNames()));
		assertEquals(Set.of("issuer", "sub"),
				Set.copyOf(JACKSON3.valueToTree(request).get("linkedAccount").propertyNames()));
		assertEquals(request, JACKSON3.readValue(JACKSON3.writeValueAsString(request),
				UntenantedLinkedAccountLookupRequest.class));
		assertEquals(Set.of("linkedAccount"), violatedPaths(new UntenantedLinkedAccountLookupRequest(null)));
		assertEquals(Set.of("linkedAccount.issuer", "linkedAccount.sub"),
				violatedPaths(new UntenantedLinkedAccountLookupRequest(new LinkedAccount(" ", ""))));
	}

	/**
	 * R690 Codex: the identity's members bind only from JSON strings, so a number or a boolean never becomes a lookup
	 * key; the legacy tenanted request keeps its binding.
	 */
	@Test
	void theUntenantedLinkedAccountLookupTakesOnlyStrings() {
		String issuer = "https://login.microsoftonline.com/72f988bf-86f1-41af-91ab-2d7cd011db47/v2.0";
		UntenantedLinkedAccountLookupRequest read = JACKSON3.readValue(
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":\"123\"}}",
				UntenantedLinkedAccountLookupRequest.class);
		assertEquals(new LinkedAccount(issuer, "123"), read.linkedAccount());
		for (String bad : List.of(
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":123}}",
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":true}}",
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":12.5}}",
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":[\"x\"]}}",
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":{\"v\":\"x\"}}}",
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":null}}",
				"{\"linkedAccount\":{\"issuer\":\"" + issuer + "\"}}",
				"{\"linkedAccount\":{\"issuer\":42,\"sub\":\"x\"}}",
				"{\"linkedAccount\":{\"issuer\":false,\"sub\":\"x\"}}",
				"{\"linkedAccount\":\"" + issuer + "#x\"}",
				"{\"linkedAccount\":null}",
				"{}")) {
			assertThrows(DatabindException.class,
					() -> JACKSON3.readValue(bad, UntenantedLinkedAccountLookupRequest.class), bad);
		}
		// The legacy request binds as it always has (the mapper's coercion applies there, unchanged).
		LinkedAccountLookupRequest legacy = JACKSON3.readValue(
				"{\"associationSeqnum\":5,\"linkedAccount\":{\"issuer\":\"" + issuer + "\",\"sub\":123}}",
				LinkedAccountLookupRequest.class);
		assertEquals("123", legacy.linkedAccount().sub());
	}

	@Test
	void eachUntenantedOutcomeRoundTrips() {
		for (UntenantedAuthenticationResponse response : List.of(
				UntenantedAuthenticationResponse.match(account(), true),
				UntenantedAuthenticationResponse.match(account(), false),
				UntenantedAuthenticationResponse.noMatch(),
				UntenantedAuthenticationResponse.legacyCredential(),
				UntenantedAuthenticationResponse.disabled())) {
			String json = JACKSON3.writeValueAsString(response);
			assertEquals(response, JACKSON3.readValue(json, UntenantedAuthenticationResponse.class), json);
		}
		JsonNode tree = JACKSON3.valueToTree(UntenantedAuthenticationResponse.disabled());
		assertEquals("DISABLED", tree.get("outcome").asString());
	}

	@Test
	void onlyAMatchCarriesARecordOrARewrite() {
		assertThrows(IllegalArgumentException.class,
				() -> new UntenantedAuthenticationResponse(UntenantedAuthenticationOutcome.MATCH, null, false));
		assertThrows(IllegalArgumentException.class,
				() -> new UntenantedAuthenticationResponse(UntenantedAuthenticationOutcome.DISABLED, account(), false));
		assertThrows(IllegalArgumentException.class,
				() -> new UntenantedAuthenticationResponse(UntenantedAuthenticationOutcome.NO_MATCH, null, true));
	}

	@Test
	void anUnknownOutcomeIsADenialThatKeepsNoRecord() {
		UntenantedAuthenticationResponse unknown = new UntenantedAuthenticationResponse(
				UntenantedAuthenticationOutcome.UNKNOWN, account(), true);
		assertEquals(UntenantedAuthenticationOutcome.UNKNOWN, unknown.outcome());
		assertEquals(Optional.empty(), unknown.optRecord());
		assertFalse(unknown.needsRewrite());
	}

	@Test
	void aBodyThatBreaksTheShapeIsRefusedWhereItIsBound() {
		assertThrows(DatabindException.class, () -> JACKSON3.readValue(
				"{\"outcome\":\"MATCH\",\"record\":null,\"needsRewrite\":false}",
				UntenantedAuthenticationResponse.class));
	}

	/**
	 * Ruling 2026-11-09 "WS review 2": an outcome a newer app adds binds, as UNKNOWN, with the default mapper (no
	 * mapper-wide unknown-enum feature), and is a denial even when the newer answer carried a record.
	 */
	@Test
	void aNewerOutcomeBindsAsUnknownAndSignsNobodyIn() {
		UntenantedAuthenticationResponse bare = JACKSON3.readValue(
				"{\"outcome\":\"MFA_REQUIRED\",\"record\":null,\"needsRewrite\":false}",
				UntenantedAuthenticationResponse.class);
		assertEquals(UntenantedAuthenticationOutcome.UNKNOWN, bare.outcome());
		assertEquals(Optional.empty(), bare.optRecord());

		ObjectNode withRecord = JACKSON3.valueToTree(UntenantedAuthenticationResponse.match(account(), true));
		withRecord.put("outcome", "MFA_REQUIRED");
		UntenantedAuthenticationResponse carried = JACKSON3.readValue(JACKSON3.writeValueAsString(withRecord),
				UntenantedAuthenticationResponse.class);
		assertEquals(UntenantedAuthenticationOutcome.UNKNOWN, carried.outcome());
		assertEquals(Optional.empty(), carried.optRecord());
		assertFalse(carried.needsRewrite());

		ObjectMapper plain = JsonMapper.builder().build();
		assertEquals(UntenantedAuthenticationOutcome.UNKNOWN, plain.readValue(
				"{\"outcome\":\"SOMETHING_NEW\",\"record\":null,\"needsRewrite\":false}",
				UntenantedAuthenticationResponse.class).outcome());
	}

	@Test
	void theAccessFactsRoundTripWithTheirSevenKeys() {
		GlobalUserAccessResponse facts = new GlobalUserAccessResponse(new GlobalUserKey(222_222L, -7L), false, true,
				true, List.of("U12", "U40"), true, true);
		JsonNode tree = JACKSON3.valueToTree(facts);
		assertEquals(Set.of("user", "disabled", "superUser", "knowledgeBaseManager", "vouchedTenantIds",
				"historyManager", "consoleAccess"), Set.copyOf(tree.propertyNames()));
		assertTrue(tree.get("historyManager").asBoolean());
		assertTrue(tree.get("consoleAccess").asBoolean());
		assertEquals(facts, JACKSON3.readValue(JACKSON3.writeValueAsString(facts), GlobalUserAccessResponse.class));
	}

	/**
	 * 6.22.0 (ruling "bind absent as false"): an answer with no consoleAccess (a web-global before it), or a JSON null,
	 * binds with consoleAccess false, as the gateway's tree read takes it (RegistryGitAccessFactsTest): the gate's
	 * closed side. Present, it binds as sent.
	 */
	@Test
	void anAnswerWithoutConsoleAccessBindsAsFalse() {
		String older = "{\"user\":{\"classid\":222222,\"seqnum\":-7},"
				+ "\"disabled\":false,\"superUser\":true,\"knowledgeBaseManager\":true,\"vouchedTenantIds\":[],"
				+ "\"historyManager\":false";
		GlobalUserAccessResponse absent = JACKSON3.readValue(older + "}", GlobalUserAccessResponse.class);
		assertFalse(absent.consoleAccess());
		assertTrue(absent.superUser());
		assertFalse(JACKSON3.readValue(older + ",\"consoleAccess\":null}", GlobalUserAccessResponse.class)
				.consoleAccess());
		assertTrue(JACKSON3.readValue(older + ",\"consoleAccess\":true}", GlobalUserAccessResponse.class)
				.consoleAccess());
		GlobalUserAccessResponse sent = new GlobalUserAccessResponse(new GlobalUserKey(222_222L, -7L), false, true, true,
				List.of("U1"), true, true);
		assertEquals(sent, JACKSON3.readValue(JACKSON3.writeValueAsString(sent), GlobalUserAccessResponse.class));
		assertFalse(new GlobalUserAccessResponse(new GlobalUserKey(222_222L, -7L), false, true, true, List.of(), false)
				.consoleAccess(), "the six-fact constructor holds no CONSOLE_ACCESS");
	}

	// ---------------------------------------------------------------- history-manager grants

	private static final GlobalUserKey GRANTEE = new GlobalUserKey(222_222L, -7L);
	private static final GlobalUserKey GRANTOR = new GlobalUserKey(222_222L, -8L);

	@Test
	void theGrantRequestsCarryAGlobalUserActorAndRequireOne() {
		HistoryManagerGrantRequest grant = new HistoryManagerGrantRequest(new TenantActor.GlobalUser(GRANTOR));
		String json = JACKSON3.writeValueAsString(grant);
		assertEquals(grant, JACKSON3.readValue(json, HistoryManagerGrantRequest.class), json);
		assertEquals("global-user", JACKSON3.valueToTree(grant).get("actor").get("kind").asString());
		HistoryManagerRevokeRequest revoke = new HistoryManagerRevokeRequest(new TenantActor.GlobalUser(GRANTOR));
		assertEquals(revoke, JACKSON3.readValue(JACKSON3.writeValueAsString(revoke), HistoryManagerRevokeRequest.class));
		assertEquals(Set.of("actor"), violatedPaths(JACKSON3.readValue("{}", HistoryManagerGrantRequest.class)));
		assertEquals(Set.of("actor"), violatedPaths(JACKSON3.readValue("{}", HistoryManagerRevokeRequest.class)));
		assertEquals(Set.of(), violatedPaths(grant));
		assertEquals(Set.of(), violatedPaths(revoke));
		assertFalse(JACKSON3.valueToTree(grant).has("actorAGlobalUser"), "the validation getter is no wire key");
	}

	/** Ruling 2026-11-09 "WS review 4": the actor is a global user, and names its key. */
	@Test
	void aGrantActorWithoutAKeyOrOfAnotherKindIsRefusedByValidation() {
		String keyless = "{\"actor\":{\"kind\":\"global-user\"}}";
		HistoryManagerGrantRequest keylessGrant = JACKSON3.readValue(keyless, HistoryManagerGrantRequest.class);
		assertTrue(keylessGrant.actor() instanceof TenantActor.GlobalUser, "binds, as the review found");
		assertEquals(Set.of("actorAGlobalUser"), violatedPaths(keylessGrant));
		assertEquals(Set.of("actorAGlobalUser"),
				violatedPaths(JACKSON3.readValue(keyless, HistoryManagerRevokeRequest.class)));

		TenantActor tenantUser = new TenantActor.TenantUser(new TenantKey(111_111L, 5L), new TenantUserKey(222_222L, 5L));
		HistoryManagerGrantRequest tenantGrant = new HistoryManagerGrantRequest(tenantUser);
		assertEquals(Set.of("actorAGlobalUser"), violatedPaths(tenantGrant));
		assertEquals(Set.of("actorAGlobalUser"), violatedPaths(JACKSON3.readValue(
				JACKSON3.writeValueAsString(tenantGrant), HistoryManagerGrantRequest.class)));
		assertEquals(Set.of("actorAGlobalUser"), violatedPaths(new HistoryManagerRevokeRequest(tenantUser)));
	}

	@Test
	void aStandingAndARevokedGrantRoundTrip() {
		HistoryManagerGrantResponse standing = new HistoryManagerGrantResponse(GRANTEE, GRANTOR,
				Instant.parse("2026-11-09T10:00:00Z"), null, null, true);
		HistoryManagerGrantResponse closed = new HistoryManagerGrantResponse(GRANTEE, GRANTOR,
				Instant.parse("2026-11-09T10:00:00Z"), Instant.parse("2026-11-10T10:00:00Z"), GRANTEE, false);
		HistoryManagerGrantsResponse listing = new HistoryManagerGrantsResponse(List.of(closed, standing));
		assertEquals(listing, JACKSON3.readValue(JACKSON3.writeValueAsString(listing), HistoryManagerGrantsResponse.class));
		assertEquals(Set.of("user", "grantedBy", "granted", "revoked", "revokedBy", "effective"),
				Set.copyOf(JACKSON3.valueToTree(closed).propertyNames()));
		assertEquals(List.of(), JACKSON3.readValue("{}", HistoryManagerGrantsResponse.class).grants());
	}

	@Test
	void aGrantResponseKeepsRevocationWhole() {
		Instant at = Instant.parse("2026-11-09T10:00:00Z");
		assertThrows(IllegalArgumentException.class,
				() -> new HistoryManagerGrantResponse(GRANTEE, GRANTOR, at, at, null, false));
		assertThrows(IllegalArgumentException.class,
				() -> new HistoryManagerGrantResponse(GRANTEE, GRANTOR, at, null, GRANTOR, false));
		assertThrows(IllegalArgumentException.class,
				() -> new HistoryManagerGrantResponse(GRANTEE, GRANTOR, at, at, GRANTOR, true));
	}

	@Test
	void aRefusalRoundTripsAndIsNeverEmpty() {
		HistoryManagerGrantRefusal refusal = new HistoryManagerGrantRefusal(
				Set.of(HistoryManagerGrantRefusal.Reason.SELF_GRANT));
		assertEquals(refusal, JACKSON3.readValue(JACKSON3.writeValueAsString(refusal), HistoryManagerGrantRefusal.class));
		assertThrows(IllegalArgumentException.class, () -> new HistoryManagerGrantRefusal(Set.of()));
		assertThrows(DatabindException.class,
				() -> JACKSON3.readValue("{\"reasons\":[]}", HistoryManagerGrantRefusal.class));
	}

	/** Ruling 2026-11-09 "WS review 2": a reason a newer app adds binds as UNKNOWN, and the refusal stays whole. */
	@Test
	void aNewerReasonBindsAsUnknown() {
		assertEquals(new HistoryManagerGrantRefusal(Set.of(HistoryManagerGrantRefusal.Reason.UNKNOWN)),
				JACKSON3.readValue("{\"reasons\":[\"SOMETHING_NEW\"]}", HistoryManagerGrantRefusal.class));
		assertEquals(new HistoryManagerGrantRefusal(Set.of(HistoryManagerGrantRefusal.Reason.SELF_GRANT,
						HistoryManagerGrantRefusal.Reason.UNKNOWN)),
				JACKSON3.readValue("{\"reasons\":[\"SELF_GRANT\",\"APPROVAL_EXPIRED\"]}",
						HistoryManagerGrantRefusal.class));
		assertEquals(Set.of(HistoryManagerGrantRefusal.Reason.UNKNOWN), JsonMapper.builder().build()
				.readValue("{\"reasons\":[\"A\",\"B\"]}", HistoryManagerGrantRefusal.class).reasons());
	}
}
