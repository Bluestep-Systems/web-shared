package dev.bluestep.global.dto.selftoken;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.consoleglobaluser.ConsoleAccessToken;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleGlobalUserWriteRefusal;
import dev.bluestep.global.dto.myaccount.MyAccountHeaders;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.24.0 refreshable-token shapes (CU-1k5g91btqvr). */
@DisplayName("6.24.0 refreshable-token shapes")
class RefreshableTokenWireTest {

	private static final ObjectMapper JACKSON3 = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final UUID ID = UUID.fromString("0b9a3c1e-6f1d-4e43-9b8c-2d3f4a5b6c7d");
	private static final Instant EXPIRES = Instant.parse("2027-02-08T10:00:00Z");

	private static Set<String> violatedPaths(Object bean) {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
			Validator validator = factory.getValidator();
			return validator.validate(bean).stream().map(ConstraintViolation::getPropertyPath).map(Object::toString)
					.collect(Collectors.toUnmodifiableSet());
		}
	}

	@Test
	@DisplayName("a mint without the flag is the 6.5.0 body byte for byte, binds, and is not refreshable")
	void mintWithoutFlag() {
		SelfTokenMintRequest old = new SelfTokenMintRequest("ci", List.of("mcp"), SelfTokenExpiry.DEFAULT, null);
		JsonNode tree = JACKSON3.readTree(JACKSON3.writeValueAsString(old));
		assertFalse(tree.has("refreshable"), "absent stays off the wire");
		SelfTokenMintRequest bound = JACKSON3.readValue("{\"alias\":\"ci\",\"scopes\":[\"mcp\"],\"expiry\":\"DEFAULT\"}",
				SelfTokenMintRequest.class);
		assertFalse(bound.asksRefreshable());
		assertEquals(Optional.empty(), Optional.ofNullable(bound.refreshable()));
	}

	@Test
	@DisplayName("a mint with the flag round-trips it")
	void mintWithFlag() {
		SelfTokenMintRequest mint = new SelfTokenMintRequest("ci", List.of("mcp"), SelfTokenExpiry.DEFAULT, null, true);
		SelfTokenMintRequest bound = JACKSON3.readValue(JACKSON3.writeValueAsString(mint), SelfTokenMintRequest.class);
		assertTrue(bound.asksRefreshable());
	}

	@Test
	@DisplayName("a view or a minted token from a web-global before 6.24.0 says nothing about the flag, never false")
	void absentFlagIsUnknown() {
		String view = "{\"id\":\"" + ID + "\",\"alias\":\"a\",\"scopes\":[],\"current\":false}";
		assertEquals(Optional.empty(), JACKSON3.readValue(view, SelfTokenView.class).optRefreshable());
		String minted = "{\"id\":\"" + ID + "\",\"token\":\"b6pt_x\",\"alias\":\"a\",\"scopes\":[]}";
		assertEquals(Optional.empty(), JACKSON3.readValue(minted, SelfTokenMinted.class).optRefreshable());
		String console = "{\"id\":\"" + ID + "\",\"alias\":\"a\",\"scopes\":[],\"live\":true}";
		assertEquals(Optional.empty(), JACKSON3.readValue(console, ConsoleAccessToken.class).optRefreshable());
	}

	@Test
	@DisplayName("the flag, when sent, round-trips on the view, the minted token and the Console's token")
	void presentFlagRoundTrips() {
		SelfTokenView view = new SelfTokenView(ID, "a", List.of(), null, EXPIRES, null, true, true);
		assertEquals(Optional.of(true),
				JACKSON3.readValue(JACKSON3.writeValueAsString(view), SelfTokenView.class).optRefreshable());
		SelfTokenMinted minted = new SelfTokenMinted(ID, "b6pt_secret", "a", List.of("mcp"), EXPIRES, false);
		assertEquals(Optional.of(false),
				JACKSON3.readValue(JACKSON3.writeValueAsString(minted), SelfTokenMinted.class).optRefreshable());
		assertFalse(minted.toString().contains("b6pt_secret"), "never the secret");
		ConsoleAccessToken token = new ConsoleAccessToken(ID, "a", List.of(), null, null, null, true, true);
		assertEquals(Optional.of(true),
				JACKSON3.readValue(JACKSON3.writeValueAsString(token), ConsoleAccessToken.class).optRefreshable());
	}

	@Test
	@DisplayName("a rotation's body: empty keeps the expiry, an instant asks for a new one")
	void rotateRequest() {
		assertEquals(Optional.empty(), JACKSON3.readValue("{}", SelfTokenRotateRequest.class).optExpiresAt());
		assertEquals(Optional.of(EXPIRES), JACKSON3.readValue("{\"expiresAt\":\"" + EXPIRES + "\"}",
				SelfTokenRotateRequest.class).optExpiresAt());
		assertEquals(Optional.empty(), SelfTokenRotateRequest.KEEP_EXPIRY.optExpiresAt());
	}

	@Test
	@DisplayName("the flag write needs its value; its answer carries the id and the value")
	void refreshableWrite() {
		SelfTokenRefreshableRequest absent = JACKSON3.readValue("{}", SelfTokenRefreshableRequest.class);
		assertEquals(Set.of("refreshable"), violatedPaths(absent));
		SelfTokenRefreshableRequest on = JACKSON3.readValue("{\"refreshable\":true}", SelfTokenRefreshableRequest.class);
		assertTrue(on.isOn());
		assertEquals(Set.of(), violatedPaths(on));
		JsonNode answer = JACKSON3.readTree(JACKSON3.writeValueAsString(new SelfTokenRefreshable(ID, true)));
		assertEquals(Set.of("id", "refreshable"), Set.copyOf(answer.propertyNames()));
	}

	@Test
	@DisplayName("the new reasons bind by name; a reader before 6.24.0 would bind them UNKNOWN")
	void newReasons() {
		for (String name : List.of("NOT_REFRESHABLE", "TOKEN_EXPIRED", "TOKEN_NOT_FOUND")) {
			assertEquals(name, SelfTokenRefusal.Reason.fromWire(name).name());
		}
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.TOKEN_NOT_FOUND,
				ConsoleGlobalUserWriteRefusal.Reason.fromWire("TOKEN_NOT_FOUND"));
	}

	@Test
	@DisplayName("a session binding is 64 lowercase hex digits, nothing else")
	void sessionBinding() {
		assertEquals("B6P-Session-Binding", MyAccountHeaders.SESSION_BINDING_HEADER);
		assertEquals("B6P-Replay-Only", SelfTokenRotateRequest.REPLAY_ONLY_HEADER);
		assertTrue(MyAccountHeaders.wellFormedBinding("0123456789abcdef".repeat(4)));
		assertFalse(MyAccountHeaders.wellFormedBinding("0123456789ABCDEF".repeat(4)));
		assertFalse(MyAccountHeaders.wellFormedBinding("0123456789abcdef".repeat(4) + "0"));
		assertFalse(MyAccountHeaders.wellFormedBinding("g".repeat(64)));
		assertFalse(MyAccountHeaders.wellFormedBinding(""));
	}
}
