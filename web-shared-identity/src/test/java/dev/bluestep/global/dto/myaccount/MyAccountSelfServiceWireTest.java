package dev.bluestep.global.dto.myaccount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.33.0 self-service shapes (CU-1k5g91btxz7). Every fixture is fictional. */
@DisplayName("6.33.0 my-account self-service shapes")
class MyAccountSelfServiceWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the password change carries the new password only, and never prints it")
	void passwordChange() {
		MyPasswordChangeRequest request = new MyPasswordChangeRequest("correct horse battery staple");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"newPassword\":\"correct horse battery staple\"}", json);
		assertEquals(request, JSON.readValue(json, MyPasswordChangeRequest.class));
		ToStringRedaction.assertRedacts(request, "newPassword", "correct horse battery staple");
		assertThrows(NullPointerException.class, () -> new MyPasswordChangeRequest(null));
	}

	@Test
	@DisplayName("the change's answer names the new counter and when")
	void credentialChanged() {
		MyCredentialChanged changed = new MyCredentialChanged(1_733_400_000_123L, Instant.parse("2026-12-05T20:00:00Z"));
		String json = JSON.writeValueAsString(changed);
		assertEquals("{\"credentialVersion\":1733400000123,\"changedAt\":\"2026-12-05T20:00:00Z\"}", json);
		assertEquals(changed, JSON.readValue(json, MyCredentialChanged.class));
	}

	@Test
	@DisplayName("the profile change carries the version, the names and the username")
	void profile() {
		MyProfileUpdateRequest request = new MyProfileUpdateRequest("7.1733400000123", "Alice", "Example",
				"alice.example");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"expectedVersion\":\"7.1733400000123\",\"firstName\":\"Alice\",\"lastName\":\"Example\","
				+ "\"username\":\"alice.example\"}", json);
		assertEquals(request, JSON.readValue(json, MyProfileUpdateRequest.class));
		Pattern username = Pattern.compile(MyProfileUpdateRequest.USERNAME_PATTERN);
		assertTrue(username.matcher("alice.example").matches());
		assertFalse(username.matcher("al").matches());
		assertFalse(username.matcher("alice example").matches());
	}

	@Test
	@DisplayName("the email change and its confirmation never print the address or the code")
	void emailChange() {
		MyEmailChangeRequest change = new MyEmailChangeRequest("7.1", "alice@new.example.test");
		String json = JSON.writeValueAsString(change);
		assertEquals("{\"expectedVersion\":\"7.1\",\"newEmail\":\"alice@new.example.test\"}", json);
		assertEquals(change, JSON.readValue(json, MyEmailChangeRequest.class));
		ToStringRedaction.assertRedacts(change, "newEmail", "alice@new.example.test");

		MyEmailChangeSent sent = new MyEmailChangeSent("a***@new.example.test", Instant.parse("2026-12-05T20:10:00Z"));
		assertEquals("{\"maskedAddress\":\"a***@new.example.test\",\"expiresAt\":\"2026-12-05T20:10:00Z\"}",
				JSON.writeValueAsString(sent));

		MyEmailConfirmRequest confirm = new MyEmailConfirmRequest("012345");
		assertEquals("{\"code\":\"012345\"}", JSON.writeValueAsString(confirm));
		ToStringRedaction.assertRedacts(confirm, "code", "012345");
		assertTrue(Pattern.compile(MyEmailConfirmRequest.CODE_PATTERN).matcher("012345").matches());
	}

	@Test
	@DisplayName("the switches answer: six booleans (a seventh from 6.37.0), and the linked identity's provider only when one is linked")
	void selfService() {
		MySelfService options = new MySelfService(true, false, false, true, true, true, null);
		String json = JSON.writeValueAsString(options);
		assertEquals("{\"passwordChange\":true,\"profile\":false,\"emailChange\":false,\"passwordReset\":true,"
				+ "\"hasPassword\":true,\"passwordAllowed\":true}", json);
		assertEquals(options, JSON.readValue(json, MySelfService.class));
		// 6.37.0's switch: written when known, and read as false from an older web-global that sends none.
		MySelfService confirming = new MySelfService(true, false, false, true, true, true, null, true);
		String confirmingJson = JSON.writeValueAsString(confirming);
		assertEquals(true, confirmingJson.endsWith(",\"emailConfirmation\":true}"), confirmingJson);
		assertEquals(confirming, JSON.readValue(confirmingJson, MySelfService.class));
		assertEquals(true, confirming.confirmsEmail());
		assertEquals(false, options.confirmsEmail());
		MySelfService sso = new MySelfService(true, true, true, true, false, false, "microsoft");
		String ssoJson = JSON.writeValueAsString(sso);
		assertEquals(true, ssoJson.endsWith("\"passwordAllowed\":false,\"ssoProvider\":\"microsoft\"}"), ssoJson);
		assertEquals(sso, JSON.readValue(ssoJson, MySelfService.class));
		assertEquals(422, MyAccountWriteRefusal.Reason.SSO_REQUIRED.status());
	}

	@Test
	@DisplayName("a linked identity's provider: microsoft for Microsoft's issuers, else the issuer's host, else sso")
	void provider() {
		assertEquals("microsoft", dev.bluestep.global.dto.globaluserrecord.LinkedAccount
				.provider("https://login.microsoftonline.com/9188040d-6c67-4c5b-b112-36a304b66dad/v2.0"));
		assertEquals("accounts.example.com",
				dev.bluestep.global.dto.globaluserrecord.LinkedAccount.provider("https://Accounts.Example.com"));
		assertEquals("sso", dev.bluestep.global.dto.globaluserrecord.LinkedAccount.provider("not a uri"));
		// 6.37.0: Google is named as the invitation's signedInWith names it, one label everywhere.
		assertEquals("google", dev.bluestep.global.dto.globaluserrecord.LinkedAccount.provider("https://accounts.google.com"));
		assertEquals("google", dev.bluestep.global.dto.globaluserrecord.LinkedAccount.provider("accounts.google.com"));
	}

	@Test
	@DisplayName("a refusal leaves absent members off the wire, carries its status, and binds an unknown reason UNKNOWN")
	void refusal() {
		MyAccountWriteRefusal tooShort = new MyAccountWriteRefusal(MyAccountWriteRefusal.Reason.PASSWORD_TOO_SHORT,
				"A password is at least 12 characters.", null, null, null, 12);
		assertEquals("{\"reason\":\"PASSWORD_TOO_SHORT\",\"message\":\"A password is at least 12 characters.\","
				+ "\"minLength\":12}", JSON.writeValueAsString(tooShort));
		assertEquals(12, tooShort.optMinLength().getAsInt());
		assertEquals(422, tooShort.reason().status());

		MyAccountWriteRefusal soon = MyAccountWriteRefusal.retryAfter(MyAccountWriteRefusal.Reason.RESEND_TOO_SOON,
				"Wait a minute.", 42);
		assertEquals("{\"reason\":\"RESEND_TOO_SOON\",\"message\":\"Wait a minute.\",\"retryAfterSeconds\":42}",
				JSON.writeValueAsString(soon));
		assertEquals(429, soon.reason().status());

		MyAccountWriteRefusal invalid = MyAccountWriteRefusal.invalid("firstName", "A first name is required.");
		assertEquals("firstName", invalid.optField().orElseThrow());

		MyAccountWriteRefusal future = JSON.readValue("{\"reason\":\"SOMETHING_NEW\",\"message\":\"x\"}",
				MyAccountWriteRefusal.class);
		assertEquals(MyAccountWriteRefusal.Reason.UNKNOWN, future.reason());
		MyAccountWriteRefusal bare = JSON.readValue("{}", MyAccountWriteRefusal.class);
		assertEquals(MyAccountWriteRefusal.Reason.UNKNOWN, bare.reason());
		assertEquals("", bare.message());
		assertEquals(403, MyAccountWriteRefusal.Reason.STEP_UP_REQUIRED.status());
		assertEquals(409, MyAccountWriteRefusal.Reason.VERSION_MISMATCH.status());
		assertEquals(503, MyAccountWriteRefusal.Reason.SELF_SERVICE_OFF.status());
		assertEquals(422, MyAccountWriteRefusal.Reason.PASSWORD_NOT_ALLOWED.status());
		assertEquals(422, MyAccountWriteRefusal.Reason.EMAIL_DOMAIN_REQUIRED.status());
		assertEquals(MyAccountWriteRefusal.Reason.EMAIL_DOMAIN_REQUIRED,
			MyAccountWriteRefusal.Reason.fromWire("EMAIL_DOMAIN_REQUIRED"));
	}
}
