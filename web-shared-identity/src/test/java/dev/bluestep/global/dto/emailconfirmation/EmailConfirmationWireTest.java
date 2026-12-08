package dev.bluestep.global.dto.emailconfirmation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.37.0 single sign-on email confirmation shapes (CU-1k5g91bubbb). Every fixture is fictional. */
@DisplayName("6.37.0 email confirmation shapes")
class EmailConfirmationWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();
	private static final GlobalUserKey USER = new GlobalUserKey(222_222L, -9_001L);
	private static final LinkedAccount GOOGLE = new LinkedAccount("https://accounts.google.com", "fictional-sub-1");

	@Test
	@DisplayName("the send names the account and the identity, and never prints the subject")
	void request() {
		EmailConfirmationRequest request = new EmailConfirmationRequest(USER, GOOGLE);
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"user\":{\"classid\":222222,\"seqnum\":-9001},\"identity\":{\"issuer\":"
				+ "\"https://accounts.google.com\",\"sub\":\"fictional-sub-1\"}}", json);
		assertEquals(request, JSON.readValue(json, EmailConfirmationRequest.class));
		assertFalse(request.toString().contains("fictional-sub-1"), request.toString());
	}

	@Test
	@DisplayName("the check carries the code, and never prints it or the subject")
	void check() {
		EmailConfirmationCheckRequest check = new EmailConfirmationCheckRequest(USER, GOOGLE, "012345");
		String json = JSON.writeValueAsString(check);
		assertEquals("{\"user\":{\"classid\":222222,\"seqnum\":-9001},\"identity\":{\"issuer\":"
				+ "\"https://accounts.google.com\",\"sub\":\"fictional-sub-1\"},\"code\":\"012345\"}", json);
		assertEquals(check, JSON.readValue(json, EmailConfirmationCheckRequest.class));
		ToStringRedaction.assertRedacts(check, "code", "012345");
		assertFalse(check.toString().contains("fictional-sub-1"), check.toString());
	}

	@Test
	@DisplayName("the answer names where it went, masked, and until when")
	void sent() {
		EmailConfirmationSent sent = new EmailConfirmationSent("a***@example.test", Instant.parse("2026-12-08T10:10:00Z"));
		String json = JSON.writeValueAsString(sent);
		assertEquals("{\"maskedAddress\":\"a***@example.test\",\"expiresAt\":\"2026-12-08T10:10:00Z\"}", json);
		assertEquals(sent, JSON.readValue(json, EmailConfirmationSent.class));
	}

	@Test
	@DisplayName("a refusal carries its status, omits what it lacks, and binds an unknown reason UNKNOWN")
	void refusal() {
		EmailConfirmationRefusal wrong = new EmailConfirmationRefusal(EmailConfirmationRefusal.Reason.CODE_INVALID,
				"That code isn't right.", null, 4);
		assertEquals("{\"reason\":\"CODE_INVALID\",\"message\":\"That code isn't right.\",\"triesLeft\":4}",
				JSON.writeValueAsString(wrong));
		assertEquals(422, wrong.reason().status());
		assertEquals(4, wrong.optTriesLeft().getAsInt());
		EmailConfirmationRefusal soon = JSON.readValue(
				"{\"reason\":\"RESEND_TOO_SOON\",\"message\":\"Wait.\",\"retryAfterSeconds\":42}",
				EmailConfirmationRefusal.class);
		assertEquals(429, soon.reason().status());
		assertEquals(42L, soon.optRetryAfterSeconds().getAsLong());
		assertEquals(409, EmailConfirmationRefusal.Reason.NOT_LINKED.status());
		assertEquals(503, EmailConfirmationRefusal.Reason.MAIL_UNAVAILABLE.status());
		assertEquals(EmailConfirmationRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"LATER\",\"message\":\"\"}", EmailConfirmationRefusal.class).reason());
		assertEquals("", JSON.readValue("{}", EmailConfirmationRefusal.class).message());
	}
}
