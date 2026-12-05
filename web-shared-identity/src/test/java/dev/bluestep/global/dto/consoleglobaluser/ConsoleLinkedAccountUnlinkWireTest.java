package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.globaluserrecord.LinkedAccount;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.22.0 unlink shapes and the linked account's opaque id. Every fixture is fictional. */
@DisplayName("6.22.0 linked-account unlink shapes")
class ConsoleLinkedAccountUnlinkWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final LinkedAccount MICROSOFT = new LinkedAccount("https://login.microsoftonline.com/t/v2.0",
			"AAAAAAAAAAAAAAAAAAAAAKx9tQ9z");

	@Test
	@DisplayName("the id is stable, 22 base64url characters, and never the subject")
	void idIsStableAndOpaque() {
		String id = ConsoleLinkedAccount.idOf(MICROSOFT);
		assertEquals(id, ConsoleLinkedAccount.idOf(new LinkedAccount(MICROSOFT.issuer(), MICROSOFT.sub())));
		assertTrue(ConsoleLinkedAccount.ID_PATTERN.matcher(id).matches(), id);
		assertFalse(id.contains("tQ9z"));
		ConsoleLinkedAccount shown = ConsoleLinkedAccount.of(MICROSOFT);
		assertEquals(Optional.of(id), shown.optId());
		assertFalse(JSON.writeValueAsString(shown).contains(MICROSOFT.sub()));
	}

	/** A pinned vector, so the derivation can never move under a Console holding an id it read. */
	@Test
	@DisplayName("the id is base64url of the first 16 bytes of SHA-256(issuer NUL subject)")
	void idVector() {
		// Python: base64.urlsafe_b64encode(hashlib.sha256(b"https://accounts.google.com\x00123456789").digest()[:16])
		assertEquals("lYx6udnuZKUZKqMR2juVwQ",
				ConsoleLinkedAccount.idOf(new LinkedAccount("https://accounts.google.com", "123456789")));
		assertEquals(expected("https://login.microsoftonline.com/t/v2.0", "é-subject"),
				ConsoleLinkedAccount.idOf(new LinkedAccount("https://login.microsoftonline.com/t/v2.0", "é-subject")));
	}

	/** An independent computation of the same rule, byte by byte. */
	static String expected(String issuer, String sub) {
		try {
			java.io.ByteArrayOutputStream bytes = new java.io.ByteArrayOutputStream();
			bytes.write(issuer.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			bytes.write(0);
			bytes.write(sub.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			byte[] digest = java.security.MessageDigest.getInstance("SHA-256").digest(bytes.toByteArray());
			return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(java.util.Arrays.copyOf(digest, 16));
		}
		catch (java.io.IOException | java.security.NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}

	@Test
	@DisplayName("one subject under two issuers, and a split moved across the separator, are different ids")
	void idIsCollisionFreeAcrossIssuers() {
		assertNotEquals(ConsoleLinkedAccount.idOf(new LinkedAccount("https://accounts.google.com", "same-subject")),
				ConsoleLinkedAccount.idOf(new LinkedAccount("https://login.microsoftonline.com/t/v2.0", "same-subject")));
		assertNotEquals(ConsoleLinkedAccount.idOf(new LinkedAccount("https://a.example", "bc")),
				ConsoleLinkedAccount.idOf(new LinkedAccount("https://a.exampleb", "c")));
		Set<String> ids = new HashSet<>();
		for (int issuer = 0; issuer < 20; issuer++) {
			for (int subject = 0; subject < 200; subject++) {
				ids.add(ConsoleLinkedAccount.idOf(new LinkedAccount("https://issuer" + issuer + ".example",
						"subject-" + subject)));
			}
		}
		assertEquals(20 * 200, ids.size());
	}

	@Test
	@DisplayName("a link from an older web-global binds with no id; a malformed id binds as none, never thrown on")
	void olderPeerAndMalformedId() {
		ConsoleLinkedAccount old = JSON.readValue(
				"{\"issuer\":\"https://x.example\",\"provider\":\"OTHER\",\"subjectHint\":\"wxyz\"}",
				ConsoleLinkedAccount.class);
		assertEquals(Optional.empty(), old.optId());
		assertEquals(new ConsoleLinkedAccount("https://x.example", LinkedAccountProvider.OTHER, "wxyz"), old);
		assertEquals(Optional.empty(),
				new ConsoleLinkedAccount("https://x.example", LinkedAccountProvider.OTHER, "wxyz", "the-subject").optId());
		for (String malformed : new String[] {"the-subject", "", "A".repeat(21), "A".repeat(23), "AAAAAAAAAAAAAAAAAAAAA+",
				"AAAAAAAAAAAAAAAAAAAAA="}) {
			assertFalse(ConsoleLinkedAccount.isWellFormedId(malformed), malformed);
			ConsoleLinkedAccount bound = JSON.readValue("{\"issuer\":\"https://x.example\",\"provider\":\"OTHER\","
					+ "\"subjectHint\":\"wxyz\",\"id\":\"" + malformed + "\"}", ConsoleLinkedAccount.class);
			assertEquals(Optional.empty(), bound.optId(), malformed);
			assertEquals(old, bound);
		}
		assertTrue(ConsoleLinkedAccount.isWellFormedId(ConsoleLinkedAccount.idOf(MICROSOFT)));
		ConsoleLinkedAccount current = ConsoleLinkedAccount.of(MICROSOFT);
		assertEquals(current, JSON.readValue(JSON.writeValueAsString(current), ConsoleLinkedAccount.class));
		assertEquals(Set.of("issuer", "provider", "subjectHint", "id"),
				Set.copyOf(JSON.valueToTree(current).propertyNames()));
	}

	@Test
	@DisplayName("the unlink request has exactly the documented wire, and its version is validated")
	void requestWire() {
		ConsoleLinkedAccountUnlinkRequest request = new ConsoleLinkedAccountUnlinkRequest("4-2");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"expectedVersion\":\"4-2\"}", json);
		assertEquals(request, JSON.readValue(json, ConsoleLinkedAccountUnlinkRequest.class));
		assertThrows(RuntimeException.class, () -> JSON.readValue("{}", ConsoleLinkedAccountUnlinkRequest.class));
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
			Validator validator = factory.getValidator();
			assertTrue(validator.validate(request).isEmpty());
			assertEquals(1, validator.validate(new ConsoleLinkedAccountUnlinkRequest(" ")).size());
			assertEquals(1, validator.validate(new ConsoleLinkedAccountUnlinkRequest(
					"1".repeat(ConsoleGlobalUserDisabledRequest.MAX_VERSION + 1))).size());
		}
	}

	@Test
	@DisplayName("the answer binds an empty or all-unknown remaining without refusing it (a reader takes it as unknown)")
	void unlinkedAnswerToleratesAnUnknownRemaining() {
		ConsoleGlobalUserDetail detail = new ConsoleGlobalUserDetail(new ConsoleGlobalUser(
				new dev.bluestep.global.dto.tenantaccess.GlobalUserKey(222_222L, 9_001L), null, null, null, null, false,
				false, null, false, null, null, null, null, null, "0", List.of()), List.of(), false, List.of(), false,
				null, null);
		ConsoleLinkedAccountUnlinked answer = new ConsoleLinkedAccountUnlinked(detail,
				List.of(SignInMethod.LINKED, SignInMethod.PASSWORD));
		assertEquals(answer, JSON.readValue(JSON.writeValueAsString(answer), ConsoleLinkedAccountUnlinked.class));
		String detailJson = JSON.writeValueAsString(detail);
		assertEquals(List.of(), JSON.readValue("{\"detail\":" + detailJson + ",\"remaining\":[]}",
				ConsoleLinkedAccountUnlinked.class).remaining());
		assertEquals(List.of(SignInMethod.UNKNOWN), JSON.readValue("{\"detail\":" + detailJson
				+ ",\"remaining\":[\"PASSKEY\"]}", ConsoleLinkedAccountUnlinked.class).remaining());
	}

	@Test
	@DisplayName("a sign-in method round trips, and an unknown one binds UNKNOWN")
	void signInMethodWire() {
		for (SignInMethod method : SignInMethod.values()) {
			assertEquals(method, JSON.readValue("\"" + method.name() + "\"", SignInMethod.class));
		}
		assertEquals(SignInMethod.UNKNOWN, JSON.readValue("\"PASSKEY\"", SignInMethod.class));
		assertEquals(List.of(SignInMethod.LINKED, SignInMethod.PASSWORD, SignInMethod.LEGACY_PASSWORD,
				SignInMethod.UNKNOWN), List.of(SignInMethod.values()));
	}

	@Test
	@DisplayName("the new refusal reasons round trip")
	void newReasons() {
		for (ConsoleGlobalUserWriteRefusal.Reason reason : List.of(
				ConsoleGlobalUserWriteRefusal.Reason.CONSOLE_ACCESS_REQUIRED,
				ConsoleGlobalUserWriteRefusal.Reason.LINKED_ACCOUNT_NOT_FOUND,
				ConsoleGlobalUserWriteRefusal.Reason.LAST_SIGN_IN_METHOD,
				ConsoleGlobalUserWriteRefusal.Reason.LINKED_ACCOUNTS_UNREADABLE)) {
			ConsoleGlobalUserWriteRefusal refusal = new ConsoleGlobalUserWriteRefusal(reason, "No.");
			assertEquals(refusal, JSON.readValue(JSON.writeValueAsString(refusal), ConsoleGlobalUserWriteRefusal.class));
		}
	}
}
