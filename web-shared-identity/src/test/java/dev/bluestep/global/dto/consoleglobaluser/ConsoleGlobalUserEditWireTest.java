package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.tenantaccess.ResellerKey;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** 6.46.0's Console profile and kind bodies and their refusals (CU-1k5g91buy2y). Every fixture is fictional. */
@DisplayName("console profile and kind shapes")
class ConsoleGlobalUserEditWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the profile body is exactly the version, both names, the username and the address")
	void profileWire() {
		ConsoleGlobalUserProfileRequest request = new ConsoleGlobalUserProfileRequest("4-2", "Ada", "Example", "ada.e",
				"ada@example.test");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"expectedVersion\":\"4-2\",\"firstName\":\"Ada\",\"lastName\":\"Example\",\"username\":\"ada.e\","
				+ "\"email\":\"ada@example.test\"}", json);
		assertEquals(request, JSON.readValue(json, ConsoleGlobalUserProfileRequest.class));
	}

	@Test
	@DisplayName("the profile body binds a null or omitted address as none")
	void profileWithoutAddress() {
		for (String json : new String[] {
				"{\"expectedVersion\":\"4-2\",\"firstName\":\"Ada\",\"lastName\":\"Example\",\"username\":\"ada.e\"}",
				"{\"expectedVersion\":\"4-2\",\"firstName\":\"Ada\",\"lastName\":\"Example\",\"username\":\"ada.e\","
						+ "\"email\":null}"}) {
			assertTrue(JSON.readValue(json, ConsoleGlobalUserProfileRequest.class).optEmail().isEmpty(), json);
		}
	}

	@Test
	@DisplayName("a profile body that omits the version, a name or the username does not bind")
	void profileRequiresTheRest() {
		String all = "\"expectedVersion\":\"4-2\",\"firstName\":\"Ada\",\"lastName\":\"Example\",\"username\":\"ada.e\"";
		for (String member : new String[] {"\"expectedVersion\":\"4-2\",", "\"firstName\":\"Ada\",",
				"\"lastName\":\"Example\",", ",\"username\":\"ada.e\""}) {
			String json = "{" + all.replace(member, "") + "}";
			assertThrows(DatabindException.class, () -> JSON.readValue(json, ConsoleGlobalUserProfileRequest.class),
					json);
		}
	}

	@Test
	@DisplayName("the profile body's sizes are validated")
	void profileValidated() {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
			Validator validator = factory.getValidator();
			String longest = "x".repeat(ConsoleGlobalUserProfileRequest.MAX_FIELD);
			assertTrue(validator.validate(new ConsoleGlobalUserProfileRequest("4-2", longest, longest, longest, longest))
					.isEmpty());
			assertEquals(1, validator.validate(new ConsoleGlobalUserProfileRequest(" ", "a", "b", "c.d", null)).size());
			assertEquals(1, validator
					.validate(new ConsoleGlobalUserProfileRequest("4-2", longest + "x", "b", "c.d", null)).size());
			assertEquals(1, validator
					.validate(new ConsoleGlobalUserProfileRequest("4-2", "a", "b", "c.d", longest + "x")).size());
		}
	}

	@Test
	@DisplayName("the profile body never prints a name, the username or the address")
	void profileToString() {
		String printed = new ConsoleGlobalUserProfileRequest("4-2", "Ada", "Example", "ada.e", "ada@example.test")
				.toString();
		for (String hidden : new String[] {"Ada", "Example", "ada.e", "ada@example.test"}) {
			assertFalse(printed.contains(hidden), printed);
		}
	}

	@Test
	@DisplayName("the kind body is exactly the version, the kind and the reseller")
	void kindWire() {
		ConsoleGlobalUserKindRequest request = new ConsoleGlobalUserKindRequest("4-2", GlobalUserKind.RESELLER_SUPER,
				new ResellerKey(900001L, 7L));
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"expectedVersion\":\"4-2\",\"kind\":\"RESELLER_SUPER\","
				+ "\"reseller\":{\"classid\":900001,\"seqnum\":7}}", json);
		assertEquals(request, JSON.readValue(json, ConsoleGlobalUserKindRequest.class));
		assertTrue(JSON.readValue("{\"expectedVersion\":\"4-2\",\"kind\":\"USER\"}", ConsoleGlobalUserKindRequest.class)
				.optReseller().isEmpty());
	}

	@Test
	@DisplayName("a kind body that omits the version or the kind does not bind")
	void kindRequiresBoth() {
		for (String json : new String[] {"{}", "{\"kind\":\"USER\"}", "{\"expectedVersion\":\"4-2\"}",
				"{\"expectedVersion\":\"4-2\",\"kind\":null}"}) {
			assertThrows(DatabindException.class, () -> JSON.readValue(json, ConsoleGlobalUserKindRequest.class), json);
		}
	}

	@Test
	@DisplayName("the 6.46.0 refusal reasons bind by name")
	void reasons() {
		for (String name : new String[] {"INVALID_NAME", "INVALID_USERNAME", "INVALID_EMAIL", "USERNAME_TAKEN",
				"EMAIL_TAKEN", "EMAIL_DOMAIN_REQUIRED", "RESELLER_INVALID", "RESELLER_NOT_FOUND",
				"FLEET_SUPER_SIGN_IN_REQUIRED"}) {
			ConsoleGlobalUserWriteRefusal refusal = JSON.readValue(
					"{\"reason\":\"" + name + "\",\"message\":\"m\"}", ConsoleGlobalUserWriteRefusal.class);
			assertEquals(name, refusal.reason().name());
		}
	}
}
