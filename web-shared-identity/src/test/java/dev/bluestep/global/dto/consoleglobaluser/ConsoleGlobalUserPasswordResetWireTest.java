package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * The Console send-reset shapes: 6.33.0's answer and refusals (CU-1k5g91btxz7), 6.42.0's body (CU-1k5g91buy2y). Every
 * fixture is fictional.
 */
@DisplayName("console send-reset shapes")
class ConsoleGlobalUserPasswordResetWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the answer names the masked address and the code's expiry")
	void sent() {
		ConsoleGlobalUserPasswordResetSent sent = new ConsoleGlobalUserPasswordResetSent("a***@example.test",
				Instant.parse("2026-12-05T20:10:00Z"));
		String json = JSON.writeValueAsString(sent);
		assertEquals("{\"maskedAddress\":\"a***@example.test\",\"expiresAt\":\"2026-12-05T20:10:00Z\"}", json);
		assertEquals(sent, JSON.readValue(json, ConsoleGlobalUserPasswordResetSent.class));
	}

	@Test
	@DisplayName("the request is exactly the version and whether the super confirms the address")
	void requestWire() {
		ConsoleGlobalUserPasswordResetRequest request = new ConsoleGlobalUserPasswordResetRequest("4-2", true);
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"expectedVersion\":\"4-2\",\"confirmsEmail\":true}", json);
		assertEquals(request, JSON.readValue(json, ConsoleGlobalUserPasswordResetRequest.class));
	}

	@Test
	@DisplayName("a request that omits either member, or nulls the confirmation, does not bind")
	void requestRequiresBoth() {
		for (String json : new String[] {"{}", "{\"expectedVersion\":\"4-2\"}", "{\"confirmsEmail\":true}",
				"{\"expectedVersion\":\"4-2\",\"confirmsEmail\":null}"}) {
			assertThrows(DatabindException.class,
					() -> JSON.readValue(json, ConsoleGlobalUserPasswordResetRequest.class), json);
		}
	}

	@Test
	@DisplayName("the request's version is validated")
	void requestValidated() {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
			Validator validator = factory.getValidator();
			String longest = "1".repeat(ConsoleGlobalUserDisabledRequest.MAX_VERSION);
			assertTrue(validator.validate(new ConsoleGlobalUserPasswordResetRequest(longest, false)).isEmpty());
			assertEquals(1, validator.validate(new ConsoleGlobalUserPasswordResetRequest(" ", false)).size());
			assertEquals(1, validator.validate(new ConsoleGlobalUserPasswordResetRequest(longest + "1", false)).size());
		}
	}

	@Test
	@DisplayName("the 6.33.0 refusal reasons bind by name")
	void reasons() {
		for (String name : new String[] {"RESET_NOT_OFFERED", "RESET_LIMIT", "RESET_UNAVAILABLE"}) {
			ConsoleGlobalUserWriteRefusal refusal = JSON.readValue(
					"{\"reason\":\"" + name + "\",\"message\":\"m\"}", ConsoleGlobalUserWriteRefusal.class);
			assertEquals(name, refusal.reason().name());
		}
	}
}
