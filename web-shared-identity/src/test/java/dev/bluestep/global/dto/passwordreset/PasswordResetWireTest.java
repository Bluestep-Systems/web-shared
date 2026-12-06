package dev.bluestep.global.dto.passwordreset;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.33.0 signed-out reset shapes (CU-1k5g91btxz7). Every fixture is fictional. */
@DisplayName("6.33.0 password reset shapes")
class PasswordResetWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the request carries the login and never prints it")
	void request() {
		PasswordResetRequest request = new PasswordResetRequest("alice@example.test");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"login\":\"alice@example.test\"}", json);
		assertEquals(request, JSON.readValue(json, PasswordResetRequest.class));
		ToStringRedaction.assertRedacts(request, "login", "alice@example.test");
	}

	@Test
	@DisplayName("the completion carries the login, the code and the password, and prints none of them")
	void completion() {
		PasswordResetCompletionRequest request = new PasswordResetCompletionRequest("alice.example", "012345",
				"correct horse battery staple");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"login\":\"alice.example\",\"code\":\"012345\",\"newPassword\":\"correct horse battery staple\"}",
				json);
		assertEquals(request, JSON.readValue(json, PasswordResetCompletionRequest.class));
		ToStringRedaction.assertRedacts(request, "login", "alice.example");
		ToStringRedaction.assertRedacts(request, "code", "012345");
		ToStringRedaction.assertRedacts(request, "newPassword", "correct horse battery staple");
	}

	@Test
	@DisplayName("the completed answer names the account and its new counter")
	void completed() {
		PasswordResetCompleted completed = new PasswordResetCompleted(new GlobalUserKey(222_222L, -9_001L), 8L);
		String json = JSON.writeValueAsString(completed);
		assertEquals("{\"user\":{\"classid\":222222,\"seqnum\":-9001},\"credentialVersion\":8}", json);
		assertEquals(completed, JSON.readValue(json, PasswordResetCompleted.class));
	}

	@Test
	@DisplayName("a refusal leaves absent members off, carries its status, and binds an unknown reason UNKNOWN")
	void refusal() {
		PasswordResetRefusal invalid = new PasswordResetRefusal(PasswordResetRefusal.Reason.CODE_INVALID,
				"That code didn't work.");
		assertEquals("{\"reason\":\"CODE_INVALID\",\"message\":\"That code didn't work.\"}",
				JSON.writeValueAsString(invalid));
		assertEquals(422, invalid.reason().status());
		PasswordResetRefusal busy = new PasswordResetRefusal(PasswordResetRefusal.Reason.HASHING_BUSY, "Busy.", 2L,
				null);
		assertEquals(2L, busy.optRetryAfterSeconds().getAsLong());
		assertEquals(429, busy.reason().status());
		assertEquals(503, PasswordResetRefusal.Reason.RESET_UNAVAILABLE.status());
		// A locked code answers CODE_INVALID (security review, finding 4): no reason says a login is real.
		assertEquals(PasswordResetRefusal.Reason.UNKNOWN, PasswordResetRefusal.Reason.fromWire("RESET_LOCKED"));
		assertEquals(PasswordResetRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"LATER\",\"message\":\"\"}", PasswordResetRefusal.class).reason());
	}
}
