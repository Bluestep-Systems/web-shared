package dev.bluestep.global.dto.myaccount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleLinkedAccount;
import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Size;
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

	@Test
	@DisplayName("6.60.0: the switches answer whether the account may change its sign-ins, absent read as false")
	void signInMethods() {
		MySelfService on = new MySelfService(true, true, true, true, false, false, "google", true, true);
		String json = JSON.writeValueAsString(on);
		assertEquals("{\"passwordChange\":true,\"profile\":true,\"emailChange\":true,\"passwordReset\":true,"
				+ "\"hasPassword\":false,\"passwordAllowed\":false,\"ssoProvider\":\"google\","
				+ "\"emailConfirmation\":true,\"signInMethods\":true}", json);
		assertEquals(on, JSON.readValue(json, MySelfService.class));
		assertTrue(on.changesSignIns());
		assertEquals(true, on.optSignInMethods().orElseThrow());

		// A 6.37.0 web-global sends none: the member is absent, and the account changes nothing.
		MySelfService older = JSON.readValue("{\"passwordChange\":true,\"profile\":true,\"emailChange\":true,"
				+ "\"passwordReset\":true,\"hasPassword\":true,\"passwordAllowed\":true,\"emailConfirmation\":true}",
				MySelfService.class);
		assertFalse(older.changesSignIns());
		assertTrue(older.optSignInMethods().isEmpty());
		MySelfService viaOldShape = new MySelfService(true, true, true, true, true, true, null, true);
		assertEquals(older, viaOldShape);
		assertFalse(JSON.writeValueAsString(viaOldShape).contains("signInMethods"));

		MySelfService off = new MySelfService(true, true, true, true, true, true, null, true, false);
		assertTrue(JSON.writeValueAsString(off).endsWith(",\"emailConfirmation\":true,\"signInMethods\":false}"));
		assertFalse(off.changesSignIns());
	}

	@Test
	@DisplayName("6.64.0: the switches answer whether a person may ask for a tenant, absent read as false")
	void tenantRequests() {
		MySelfService on = new MySelfService(true, true, true, true, true, true, null, true, true, true);
		String json = JSON.writeValueAsString(on);
		assertTrue(json.endsWith(",\"signInMethods\":true,\"tenantRequests\":true}"), json);
		assertEquals(on, JSON.readValue(json, MySelfService.class));
		assertTrue(on.asksForTenants());

		MySelfService older = new MySelfService(true, true, true, true, true, true, null, true, true);
		assertFalse(JSON.writeValueAsString(older).contains("tenantRequests"));
		assertEquals(older, JSON.readValue(JSON.writeValueAsString(older), MySelfService.class));
		assertTrue(older.optTenantRequests().isEmpty());
		assertFalse(older.asksForTenants());
	}

	@Test
	@DisplayName("6.60.0: the link carries the provider and the identity, and prints only the provider")
	void link() {
		MyLinkRequest request = new MyLinkRequest("google", "https://accounts.google.com", "109876543210987654321");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"provider\":\"google\",\"issuer\":\"https://accounts.google.com\","
				+ "\"subject\":\"109876543210987654321\"}", json);
		assertEquals(request, JSON.readValue(json, MyLinkRequest.class));
		ToStringRedaction.assertRedacts(request, "subject", "109876543210987654321");
		ToStringRedaction.assertRedacts(request, "issuer", "https://accounts.google.com");
		assertTrue(request.toString().contains("provider=google"), request.toString());
		assertThrows(NullPointerException.class, () -> new MyLinkRequest(null, "i", "s"));
		assertThrows(NullPointerException.class, () -> new MyLinkRequest("google", null, "s"));
		assertThrows(NullPointerException.class, () -> new MyLinkRequest("google", "i", null));
		assertThrows(RuntimeException.class, () -> JSON.readValue("{\"provider\":\"google\","
				+ "\"issuer\":\"https://accounts.google.com\"}", MyLinkRequest.class));
		assertEquals(1000, MyLinkRequest.MAX_IDENTITY);
	}

	@Test
	@DisplayName("6.60.0: the password instead carries the new password only, and never prints it")
	void passwordInstead() {
		MyPasswordInsteadRequest request = new MyPasswordInsteadRequest("correct horse battery staple");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"newPassword\":\"correct horse battery staple\"}", json);
		assertEquals(request, JSON.readValue(json, MyPasswordInsteadRequest.class));
		ToStringRedaction.assertRedacts(request, "newPassword", "correct horse battery staple");
		assertThrows(NullPointerException.class, () -> new MyPasswordInsteadRequest(null));
	}

	@Test
	@DisplayName("6.60.0: the removal names the session's provider, and nothing for a password session")
	void removal() {
		MySignInRemovalRequest sso = new MySignInRemovalRequest("microsoft");
		String json = JSON.writeValueAsString(sso);
		assertEquals("{\"sessionProvider\":\"microsoft\"}", json);
		assertEquals(sso, JSON.readValue(json, MySignInRemovalRequest.class));
		assertEquals("microsoft", sso.optSessionProvider().orElseThrow());

		MySignInRemovalRequest password = new MySignInRemovalRequest(null);
		assertEquals("{}", JSON.writeValueAsString(password));
		assertEquals(password, JSON.readValue("{}", MySignInRemovalRequest.class));
		assertTrue(password.optSessionProvider().isEmpty());
	}

	@Test
	@DisplayName("6.60.0: the answer lists the identities left, and the counter only when the change moved it")
	void signInsChanged() {
		ConsoleLinkedAccount google = ConsoleLinkedAccount.of(
				new LinkedAccount("https://accounts.google.com", "109876543210987654321"));
		List<ConsoleLinkedAccount> accounts = new ArrayList<>(List.of(google));
		MySignInsChanged linked = new MySignInsChanged(accounts, null, Instant.parse("2026-12-17T20:00:00Z"));
		accounts.clear();
		assertEquals(List.of(google), linked.linkedAccounts());
		assertThrows(UnsupportedOperationException.class, () -> linked.linkedAccounts().add(google));
		String json = JSON.writeValueAsString(linked);
		assertEquals("{\"linkedAccounts\":[{\"issuer\":\"https://accounts.google.com\",\"provider\":\"GOOGLE\","
				+ "\"subjectHint\":\"4321\",\"id\":\"" + google.optId().orElseThrow() + "\"}],"
				+ "\"at\":\"2026-12-17T20:00:00Z\"}", json);
		assertEquals(linked, JSON.readValue(json, MySignInsChanged.class));
		assertTrue(linked.optCredentialVersion().isEmpty());

		MySignInsChanged instead = new MySignInsChanged(List.of(), 1_766_000_000_123L,
				Instant.parse("2026-12-17T20:05:00Z"));
		String insteadJson = JSON.writeValueAsString(instead);
		assertEquals("{\"linkedAccounts\":[],\"credentialVersion\":1766000000123,\"at\":\"2026-12-17T20:05:00Z\"}",
				insteadJson);
		assertEquals(instead, JSON.readValue(insteadJson, MySignInsChanged.class));
		assertEquals(1_766_000_000_123L, instead.optCredentialVersion().getAsLong());

		assertThrows(NullPointerException.class, () -> new MySignInsChanged(null, null, Instant.EPOCH));
		assertThrows(NullPointerException.class, () -> new MySignInsChanged(List.of(), null, null));
	}

	@Test
	@DisplayName("6.60.0: the sign-in refusals carry their statuses and bind by name")
	void signInRefusals() {
		assertEquals(409, MyAccountWriteRefusal.Reason.IDENTITY_LINKED.status());
		assertEquals(409, MyAccountWriteRefusal.Reason.ALREADY_LINKED.status());
		assertEquals(409, MyAccountWriteRefusal.Reason.LAST_SIGN_IN.status());
		assertEquals(422, MyAccountWriteRefusal.Reason.NOT_LINKED.status());
		assertEquals(409, MyAccountWriteRefusal.Reason.SIGN_IN_IN_USE.status());
		assertEquals(403, MyAccountWriteRefusal.Reason.SIGN_IN_CHANGE_NOT_ALLOWED.status());
		assertEquals(403, MyAccountWriteRefusal.Reason.STEP_UP_STALE.status());
		// Not a 404: a 404 with a body is the contract's not-served answer.
		assertEquals(409, MyAccountWriteRefusal.Reason.LINKED_ACCOUNT_NOT_FOUND.status());
		assertEquals(503, MyAccountWriteRefusal.Reason.LINKED_ACCOUNTS_UNREADABLE.status());
		for (MyAccountWriteRefusal.Reason reason : List.of(MyAccountWriteRefusal.Reason.IDENTITY_LINKED,
				MyAccountWriteRefusal.Reason.ALREADY_LINKED, MyAccountWriteRefusal.Reason.LAST_SIGN_IN,
				MyAccountWriteRefusal.Reason.NOT_LINKED, MyAccountWriteRefusal.Reason.SIGN_IN_IN_USE,
				MyAccountWriteRefusal.Reason.SIGN_IN_CHANGE_NOT_ALLOWED, MyAccountWriteRefusal.Reason.STEP_UP_STALE,
				MyAccountWriteRefusal.Reason.LINKED_ACCOUNT_NOT_FOUND,
				MyAccountWriteRefusal.Reason.LINKED_ACCOUNTS_UNREADABLE)) {
			MyAccountWriteRefusal refusal = new MyAccountWriteRefusal(reason, "x");
			String json = JSON.writeValueAsString(refusal);
			assertEquals("{\"reason\":\"" + reason.name() + "\",\"message\":\"x\"}", json);
			assertEquals(refusal, JSON.readValue(json, MyAccountWriteRefusal.class));
		}
		// The Console's LAST_SIGN_IN_METHOD is not My Account's reason.
		assertEquals(MyAccountWriteRefusal.Reason.UNKNOWN, MyAccountWriteRefusal.Reason.fromWire("LAST_SIGN_IN_METHOD"));
	}

	@Test
	@DisplayName("6.60.0: the sign-in changes' bodies are validated: no blank identity, no oversized member")
	void signInValidation() {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
			Validator validator = factory.getValidator();
			String subject = "109876543210987654321";
			assertTrue(validator.validate(new MyLinkRequest("google", "https://accounts.google.com", subject)).isEmpty());
			assertEquals(1, validator.validate(new MyLinkRequest(" ", "https://accounts.google.com", subject)).size());
			assertEquals(1, validator.validate(new MyLinkRequest("google", "", subject)).size());
			assertEquals(1, validator.validate(new MyLinkRequest("google", "https://accounts.google.com", " ")).size());
			assertEquals(1, validator.validate(new MyLinkRequest("x".repeat(MyLinkRequest.MAX_PROVIDER + 1),
					"https://accounts.google.com", subject)).size());
			assertEquals(1, validator.validate(new MyLinkRequest("google", "https://accounts.google.com",
					"s".repeat(MyLinkRequest.MAX_IDENTITY + 1))).size());

			assertTrue(validator.validate(new MySignInRemovalRequest(null)).isEmpty());
			assertTrue(validator.validate(new MySignInRemovalRequest("x".repeat(MyLinkRequest.MAX_PROVIDER))).isEmpty());
			assertEquals(1, validator.validate(
					new MySignInRemovalRequest("x".repeat(MyLinkRequest.MAX_PROVIDER + 1))).size());

			assertTrue(validator.validate(
					new MyPasswordInsteadRequest("p".repeat(MyPasswordChangeRequest.MAX_PASSWORD))).isEmpty());
			assertEquals(1, validator.validate(
					new MyPasswordInsteadRequest("p".repeat(MyPasswordChangeRequest.MAX_PASSWORD + 1))).size());
		}
		// The identity is read as LinkedAccount holds it: the same ceiling on both halves.
		for (RecordComponent component : LinkedAccount.class.getRecordComponents()) {
			assertEquals(MyLinkRequest.MAX_IDENTITY, sizeOf(component), component.getName());
		}
	}

	/** The {@code @Size(max)} on a record component, as its private field carries it; -1 when it has none. */
	private static int sizeOf(RecordComponent component) {
		try {
			Size size = component.getDeclaringRecord().getDeclaredField(component.getName()).getAnnotation(Size.class);
			return size == null ? -1 : size.max();
		}
		catch (NoSuchFieldException e) {
			throw new AssertionError(e);
		}
	}
}
