package dev.bluestep.global.dto.signup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleGlobalUserProfileRequest;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.56.0 self sign-up shapes (CU-1k5g91bvd81). Every fixture is fictional. */
@DisplayName("6.56.0 sign-up shapes")
class SignUpWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the request carries the address and never prints it")
	void request() {
		SignUpStartRequest request = new SignUpStartRequest("alice@example.test");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"email\":\"alice@example.test\"}", json);
		assertEquals(request, JSON.readValue(json, SignUpStartRequest.class));
		ToStringRedaction.assertRedacts(request, "email", "alice@example.test");
		assertThrows(DatabindException.class, () -> JSON.readValue("{}", SignUpStartRequest.class));
	}

	@Test
	@DisplayName("6.65.0: a bare string is still no request, though the record has a one-string constructor")
	void aBareStringIsNoRequest() {
		assertThrows(DatabindException.class,
				() -> JSON.readValue("\"alice@example.test\"", SignUpStartRequest.class));
		assertThrows(DatabindException.class, () -> JSON.readValue("\"\"", SignUpStartRequest.class));
	}

	@Test
	@DisplayName("6.65.0: the browser's mark is the last member of the three requests, never printed; an old body binds with none")
	void browserMark() {
		String mark = "0123456789abcdef0123456789abcdef";
		SignUpStartRequest start = new SignUpStartRequest("alice@example.test", mark);
		SignUpCompletionRequest completion = new SignUpCompletionRequest("alice@example.test", "012345",
				"alice.example", "Alice", "Example", "correct horse battery staple", mark);
		SignUpProviderCompletionRequest provider = new SignUpProviderCompletionRequest("alice@example.test", "012345",
				"alice.example", "Alice", "Example", "google", "https://accounts.google.com", "subject-0001", mark);
		assertEquals("{\"email\":\"alice@example.test\",\"browserMark\":\"" + mark + "\"}",
				JSON.writeValueAsString(start));
		for (Record request : new Record[] {start, completion, provider}) {
			String json = JSON.writeValueAsString(request);
			assertTrue(json.endsWith(",\"browserMark\":\"" + mark + "\"}"), json);
			assertEquals(request, JSON.readValue(json, request.getClass()));
			ToStringRedaction.assertRedacts(request, "browserMark", mark);
		}
		assertNull(JSON.readValue("{\"email\":\"alice@example.test\"}", SignUpStartRequest.class).browserMark());
	}

	@Test
	@DisplayName("6.65.0: at most 64 characters of a mark are read, on each of the three")
	void browserMarkIsBounded() throws NoSuchFieldException {
		for (Class<?> request : new Class<?>[] {SignUpStartRequest.class, SignUpCompletionRequest.class,
				SignUpProviderCompletionRequest.class}) {
			assertEquals(64, request.getDeclaredField("browserMark").getAnnotation(Size.class).max(),
					request.getSimpleName());
		}
	}

	@Test
	@DisplayName("the started answer is only when a code would stop working")
	void started() {
		SignUpStarted started = new SignUpStarted(Instant.parse("2026-12-15T20:10:00Z"));
		String json = JSON.writeValueAsString(started);
		assertEquals("{\"expiresAt\":\"2026-12-15T20:10:00Z\"}", json);
		assertEquals(started, JSON.readValue(json, SignUpStarted.class));
	}

	@Test
	@DisplayName("the completion carries all six members and prints none of them")
	void completion() {
		SignUpCompletionRequest request = new SignUpCompletionRequest("alice@example.test", "012345", "alice.example",
				"Alice", "Example", "correct horse battery staple");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"email\":\"alice@example.test\",\"code\":\"012345\",\"username\":\"alice.example\","
				+ "\"firstName\":\"Alice\",\"lastName\":\"Example\",\"password\":\"correct horse battery staple\"}", json);
		assertEquals(request, JSON.readValue(json, SignUpCompletionRequest.class));
		ToStringRedaction.assertRedacts(request, "email", "alice@example.test");
		ToStringRedaction.assertRedacts(request, "code", "012345");
		ToStringRedaction.assertRedacts(request, "username", "alice.example");
		ToStringRedaction.assertRedacts(request, "firstName", "Alice");
		ToStringRedaction.assertRedacts(request, "lastName", "Example");
		ToStringRedaction.assertRedacts(request, "password", "correct horse battery staple");
	}

	@Test
	@DisplayName("a completion that omits a member does not bind")
	void completionRequiresEveryMember() {
		assertThrows(DatabindException.class, () -> JSON.readValue(
				"{\"email\":\"alice@example.test\",\"code\":\"012345\",\"username\":\"alice.example\","
						+ "\"firstName\":\"Alice\",\"lastName\":\"Example\"}",
				SignUpCompletionRequest.class));
	}

	@Test
	@DisplayName("6.60.0: the provider completion carries all eight members and prints only the provider")
	void providerCompletion() {
		SignUpProviderCompletionRequest request = new SignUpProviderCompletionRequest("alice@example.test", "012345",
				"alice.example", "Alice", "Example", "google", "https://accounts.google.com", "subject-0001");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"email\":\"alice@example.test\",\"code\":\"012345\",\"username\":\"alice.example\","
				+ "\"firstName\":\"Alice\",\"lastName\":\"Example\",\"provider\":\"google\","
				+ "\"issuer\":\"https://accounts.google.com\",\"subject\":\"subject-0001\"}", json);
		assertEquals(request, JSON.readValue(json, SignUpProviderCompletionRequest.class));
		ToStringRedaction.assertRedacts(request, "email", "alice@example.test");
		ToStringRedaction.assertRedacts(request, "code", "012345");
		ToStringRedaction.assertRedacts(request, "username", "alice.example");
		ToStringRedaction.assertRedacts(request, "firstName", "Alice");
		ToStringRedaction.assertRedacts(request, "lastName", "Example");
		ToStringRedaction.assertRedacts(request, "issuer", "https://accounts.google.com");
		ToStringRedaction.assertRedacts(request, "subject", "subject-0001");
		assertTrue(request.toString().contains("provider=google"));
	}

	@Test
	@DisplayName("6.60.0: a provider completion that omits a member does not bind, and it has no password")
	void providerCompletionRequiresEveryMember() {
		assertThrows(DatabindException.class, () -> JSON.readValue(
				"{\"email\":\"alice@example.test\",\"code\":\"012345\",\"username\":\"alice.example\","
						+ "\"firstName\":\"Alice\",\"lastName\":\"Example\",\"provider\":\"google\","
						+ "\"issuer\":\"https://accounts.google.com\"}",
				SignUpProviderCompletionRequest.class));
		assertThrows(DatabindException.class, () -> JSON.readValue(
				"{\"email\":\"alice@example.test\",\"code\":\"012345\",\"username\":\"alice.example\","
						+ "\"firstName\":\"Alice\",\"lastName\":\"Example\",\"provider\":\"google\","
						+ "\"issuer\":\"https://accounts.google.com\",\"subject\":\"subject-0001\",\"password\":\"x\"}",
				SignUpProviderCompletionRequest.class));
	}

	@Test
	@DisplayName("6.60.0: an identity an account already carries is 409, and an older consumer reads it UNKNOWN by name")
	void identityLinked() {
		assertEquals(409, SignUpRefusal.Reason.IDENTITY_LINKED.status());
		assertEquals(SignUpRefusal.Reason.IDENTITY_LINKED, SignUpRefusal.Reason.fromWire("IDENTITY_LINKED"));
		assertEquals("{\"reason\":\"IDENTITY_LINKED\",\"message\":\"That sign-in already has an account.\"}",
				JSON.writeValueAsString(new SignUpRefusal(SignUpRefusal.Reason.IDENTITY_LINKED,
						"That sign-in already has an account.")));
	}

	@Test
	@DisplayName("the username and name rules are the Console profile edit's")
	void rulesMatchTheConsole() {
		assertEquals(ConsoleGlobalUserProfileRequest.USERNAME_PATTERN, SignUpCompletionRequest.USERNAME_PATTERN);
		assertEquals(ConsoleGlobalUserProfileRequest.MAX_NAME, SignUpCompletionRequest.MAX_NAME);
		Pattern username = Pattern.compile(SignUpCompletionRequest.USERNAME_PATTERN);
		assertTrue(username.matcher("a.b-c_1").matches());
		assertFalse(username.matcher("ab").matches());
		assertFalse(username.matcher("alice@example.test").matches());
		assertFalse(username.matcher("a".repeat(51)).matches());
	}

	@Test
	@DisplayName("the completed answer names the new account")
	void completed() {
		SignUpCompleted completed = new SignUpCompleted(new GlobalUserKey(222_222L, -9_001L));
		String json = JSON.writeValueAsString(completed);
		assertEquals("{\"user\":{\"classid\":222222,\"seqnum\":-9001}}", json);
		assertEquals(completed, JSON.readValue(json, SignUpCompleted.class));
	}

	@Test
	@DisplayName("a refusal leaves absent members off, carries its status, and binds an unknown reason UNKNOWN")
	void refusal() {
		SignUpRefusal invalid = new SignUpRefusal(SignUpRefusal.Reason.CODE_INVALID, "That code didn't work.");
		assertEquals("{\"reason\":\"CODE_INVALID\",\"message\":\"That code didn't work.\"}",
				JSON.writeValueAsString(invalid));
		assertEquals(422, invalid.reason().status());
		SignUpRefusal tooShort = new SignUpRefusal(SignUpRefusal.Reason.PASSWORD_TOO_SHORT, "Too short.", null, 12);
		assertEquals("{\"reason\":\"PASSWORD_TOO_SHORT\",\"message\":\"Too short.\",\"minLength\":12}",
				JSON.writeValueAsString(tooShort));
		assertEquals(12, tooShort.optMinLength().getAsInt());
		SignUpRefusal busy = new SignUpRefusal(SignUpRefusal.Reason.HASHING_BUSY, "Busy.", 2L, null);
		assertEquals(2L, busy.optRetryAfterSeconds().getAsLong());
		assertEquals(429, busy.reason().status());
		SignUpRefusal limited = new SignUpRefusal(SignUpRefusal.Reason.RATE_LIMITED, "Later.", 60L, null);
		assertEquals("{\"reason\":\"RATE_LIMITED\",\"message\":\"Later.\",\"retryAfterSeconds\":60}",
				JSON.writeValueAsString(limited));
		assertEquals(429, limited.reason().status());
		assertEquals(409, SignUpRefusal.Reason.USERNAME_TAKEN.status());
		assertEquals(503, SignUpRefusal.Reason.SIGN_UP_UNAVAILABLE.status());
		for (SignUpRefusal.Reason reason : new SignUpRefusal.Reason[] {SignUpRefusal.Reason.EMAIL_INVALID,
				SignUpRefusal.Reason.NAME_INVALID, SignUpRefusal.Reason.USERNAME_INVALID,
				SignUpRefusal.Reason.PASSWORD_TOO_SHORT, SignUpRefusal.Reason.PASSWORD_REJECTED}) {
			assertEquals(422, reason.status(), reason.name());
		}
		// No reason says an address has an account, or that a code is locked: both answer CODE_INVALID.
		assertEquals(SignUpRefusal.Reason.UNKNOWN, SignUpRefusal.Reason.fromWire("EMAIL_TAKEN"));
		assertEquals(SignUpRefusal.Reason.UNKNOWN, SignUpRefusal.Reason.fromWire("CODE_LOCKED"));
		assertEquals(SignUpRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"LATER\",\"message\":\"\"}", SignUpRefusal.class).reason());
	}

	@Test
	@DisplayName("an address's normal form: stripped, NFC, lower-cased; a Kelvin sign and any case are one address")
	void normalForm() {
		assertEquals("kelvin@example.test", SignUpAddresses.normal("  KELVIN@Example.TEST "));
		assertEquals("kelvin@example.test", SignUpAddresses.normal("\u212Aelvin@example.test"));
		assertEquals(SignUpAddresses.normal("Jos\u00E9@example.test"), SignUpAddresses.normal("JOSE\u0301@example.test"));
		assertEquals("i@example.test", SignUpAddresses.normal("I@example.test"), "ROOT, never a Turkish dotless i");
	}
}
