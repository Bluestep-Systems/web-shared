package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.33.0 Console send-reset shapes (CU-1k5g91btxz7). Every fixture is fictional. */
@DisplayName("6.33.0 console send-reset shapes")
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
	@DisplayName("the new refusal reasons bind by name")
	void reasons() {
		for (String name : new String[] {"RESET_NOT_OFFERED", "RESET_LIMIT", "RESET_UNAVAILABLE"}) {
			ConsoleGlobalUserWriteRefusal refusal = JSON.readValue(
					"{\"reason\":\"" + name + "\",\"message\":\"m\"}", ConsoleGlobalUserWriteRefusal.class);
			assertEquals(name, refusal.reason().name());
		}
	}
}
