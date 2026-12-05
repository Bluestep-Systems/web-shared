package dev.bluestep.global.dto.signincode;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.33.0 sign-in code mail shapes (CU-1k5g91btxz7). Every fixture is fictional. */
@DisplayName("6.33.0 sign-in code mail shapes")
class SignInCodeMailWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the request names the account, the code and its minutes, and never prints the code")
	void request() {
		SignInCodeMailRequest request = new SignInCodeMailRequest(new GlobalUserKey(222_222L, -9_001L), "012345", 10);
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"user\":{\"classid\":222222,\"seqnum\":-9001},\"code\":\"012345\",\"minutes\":10}", json);
		assertEquals(request, JSON.readValue(json, SignInCodeMailRequest.class));
		ToStringRedaction.assertRedacts(request, "code", "012345");
	}

	@Test
	@DisplayName("a refusal carries its status and binds an unknown reason UNKNOWN")
	void refusal() {
		SignInCodeMailRefusal limited = new SignInCodeMailRefusal(SignInCodeMailRefusal.Reason.RATE_LIMITED, "Later.",
				30L);
		assertEquals("{\"reason\":\"RATE_LIMITED\",\"message\":\"Later.\",\"retryAfterSeconds\":30}",
				JSON.writeValueAsString(limited));
		assertEquals(429, limited.reason().status());
		assertEquals(409, SignInCodeMailRefusal.Reason.NO_ADDRESS.status());
		assertEquals(SignInCodeMailRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"LATER\",\"message\":\"\"}", SignInCodeMailRefusal.class).reason());
	}
}
