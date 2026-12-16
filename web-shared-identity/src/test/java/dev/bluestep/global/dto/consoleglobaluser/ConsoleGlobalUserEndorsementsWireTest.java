package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.20.0 Console endorsement write shape, and its 6.52.0 custom-token add. Every fixture is fictional. */
@DisplayName("6.20.0 Console endorsement write shape")
class ConsoleGlobalUserEndorsementsWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static Validator validator() {
		try (ValidatorFactory factory = Validation.byDefaultProvider().configure()
				.messageInterpolator(new ParameterMessageInterpolator())
				.buildValidatorFactory()) {
			return factory.getValidator();
		}
	}

	@Test
	@DisplayName("a request keeping a subset has exactly the documented wire and round trips")
	void subsetWire() {
		ConsoleGlobalUserEndorsementsRequest request = new ConsoleGlobalUserEndorsementsRequest("4-2",
				List.of("ENGINEER", "TECH"), List.of("customThing"));
		String json = JSON.writeValueAsString(request);

		assertEquals("{\"expectedVersion\":\"4-2\",\"endorsements\":[\"ENGINEER\",\"TECH\"],"
				+ "\"keepUnrecognized\":[\"customThing\"]}", json);
		assertEquals(request, JSON.readValue(json, ConsoleGlobalUserEndorsementsRequest.class));
	}

	@Test
	@DisplayName("keepUnrecognized absent or null keeps every token; an empty list keeps none")
	void keepAllAndKeepNone() {
		ConsoleGlobalUserEndorsementsRequest all = new ConsoleGlobalUserEndorsementsRequest("7", List.of());
		assertEquals(Optional.empty(), all.optKeepUnrecognized());
		assertEquals(all, JSON.readValue("{\"expectedVersion\":\"7\",\"endorsements\":[]}",
				ConsoleGlobalUserEndorsementsRequest.class));
		assertEquals(all, JSON.readValue("{\"expectedVersion\":\"7\",\"endorsements\":[],\"keepUnrecognized\":null}",
				ConsoleGlobalUserEndorsementsRequest.class));
		assertEquals(all, JSON.readValue(JSON.writeValueAsString(all), ConsoleGlobalUserEndorsementsRequest.class));

		ConsoleGlobalUserEndorsementsRequest none = JSON.readValue(
				"{\"expectedVersion\":\"7\",\"endorsements\":[\"TECH\"],\"keepUnrecognized\":[]}",
				ConsoleGlobalUserEndorsementsRequest.class);
		assertEquals(Optional.of(List.of()), none.optKeepUnrecognized());
		assertEquals(none, JSON.readValue(JSON.writeValueAsString(none), ConsoleGlobalUserEndorsementsRequest.class));
	}

	@Test
	@DisplayName("an omitted version or list, or a null entry, is refused, never read as none")
	void omittedMembersAreRefused() {
		assertThrows(RuntimeException.class, () -> JSON.readValue("{\"expectedVersion\":\"4\"}",
				ConsoleGlobalUserEndorsementsRequest.class));
		assertThrows(RuntimeException.class, () -> JSON.readValue("{\"endorsements\":[]}",
				ConsoleGlobalUserEndorsementsRequest.class));
		assertThrows(RuntimeException.class, () -> JSON.readValue(
				"{\"expectedVersion\":\"4\",\"endorsements\":[null]}", ConsoleGlobalUserEndorsementsRequest.class));
		assertThrows(RuntimeException.class, () -> JSON.readValue(
				"{\"expectedVersion\":\"4\",\"endorsements\":[],\"keepUnrecognized\":[null]}",
				ConsoleGlobalUserEndorsementsRequest.class));
	}

	@Test
	@DisplayName("the lists are copied: a caller's later change does not reach the request")
	void copied() {
		List<String> ids = new ArrayList<>(List.of("TECH"));
		ConsoleGlobalUserEndorsementsRequest request = new ConsoleGlobalUserEndorsementsRequest("1", ids);
		ids.add("ENGINEER");
		assertEquals(List.of("TECH"), request.endorsements());
	}

	@Test
	@DisplayName("a blank or overlong version, or overlong lists, fail validation")
	void validated() {
		Validator validator = validator();
		assertTrue(validator.validate(new ConsoleGlobalUserEndorsementsRequest("4-2", List.of("TECH"),
				List.of("x"))).isEmpty());
		assertEquals(1, validator.validate(new ConsoleGlobalUserEndorsementsRequest(" ", List.of())).size());
		assertEquals(1, validator.validate(new ConsoleGlobalUserEndorsementsRequest(
				"1".repeat(ConsoleGlobalUserDisabledRequest.MAX_VERSION + 1), List.of())).size());
		assertEquals(1, validator.validate(new ConsoleGlobalUserEndorsementsRequest("1",
				Collections.nCopies(ConsoleGlobalUserEndorsementsRequest.MAX_ENDORSEMENTS + 1, "TECH"))).size());
		assertEquals(1, validator.validate(new ConsoleGlobalUserEndorsementsRequest("1", List.of(),
				Collections.nCopies(ConsoleGlobalUserEndorsementsRequest.MAX_KEPT + 1, "x"))).size());
	}

	@Test
	@DisplayName("the 6.20.0 reasons round trip; a 6.18.0 reader's forward binding reads any of them as UNKNOWN")
	void newReasons() {
		for (ConsoleGlobalUserWriteRefusal.Reason reason : List.of(ConsoleGlobalUserWriteRefusal.Reason.ENDORSE_REQUIRED,
				ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN_ENDORSEMENT,
				ConsoleGlobalUserWriteRefusal.Reason.KEEP_NOT_STORED, ConsoleGlobalUserWriteRefusal.Reason.TOO_LONG,
				ConsoleGlobalUserWriteRefusal.Reason.ENDORSEMENTS_UNAVAILABLE)) {
			ConsoleGlobalUserWriteRefusal refusal = new ConsoleGlobalUserWriteRefusal(reason, "No.");
			assertEquals(refusal, JSON.readValue(JSON.writeValueAsString(refusal), ConsoleGlobalUserWriteRefusal.class));
		}
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN,
				ConsoleGlobalUserWriteRefusal.Reason.fromWire("ENDORSE_REQUIRED_SOMEDAY"));
	}
	@Test
	@DisplayName("6.52.0: a request adding custom tokens has exactly the documented wire and round trips")
	void addWire() {
		ConsoleGlobalUserEndorsementsRequest request = new ConsoleGlobalUserEndorsementsRequest("4-2",
				List.of("TECH"), List.of(), List.of("FICTIONAL_ONE", "fictional-two"));
		String json = JSON.writeValueAsString(request);

		assertEquals("{\"expectedVersion\":\"4-2\",\"endorsements\":[\"TECH\"],\"keepUnrecognized\":[],"
				+ "\"addUnrecognized\":[\"FICTIONAL_ONE\",\"fictional-two\"]}", json);
		assertEquals(request, JSON.readValue(json, ConsoleGlobalUserEndorsementsRequest.class));
	}

	@Test
	@DisplayName("6.52.0: addUnrecognized absent, null or empty adds none, and an empty one stays off the wire")
	void addAbsentIsNone() {
		ConsoleGlobalUserEndorsementsRequest none = new ConsoleGlobalUserEndorsementsRequest("7", List.of("TECH"),
				List.of("kept"));
		assertEquals(List.of(), none.addUnrecognized());
		assertEquals(none, new ConsoleGlobalUserEndorsementsRequest("7", List.of("TECH"), List.of("kept"), null));
		assertEquals(none, JSON.readValue("{\"expectedVersion\":\"7\",\"endorsements\":[\"TECH\"],"
				+ "\"keepUnrecognized\":[\"kept\"],\"addUnrecognized\":null}", ConsoleGlobalUserEndorsementsRequest.class));
		assertEquals(none, JSON.readValue("{\"expectedVersion\":\"7\",\"endorsements\":[\"TECH\"],"
				+ "\"keepUnrecognized\":[\"kept\"],\"addUnrecognized\":[]}", ConsoleGlobalUserEndorsementsRequest.class));
		assertEquals("{\"expectedVersion\":\"7\",\"endorsements\":[\"TECH\"],\"keepUnrecognized\":[\"kept\"]}",
				JSON.writeValueAsString(none));
		assertEquals(List.of(), new ConsoleGlobalUserEndorsementsRequest("7", List.of()).addUnrecognized());
	}

	@Test
	@DisplayName("6.52.0: a null added token is refused; the added list is copied")
	void addNullEntryRefusedAndCopied() {
		assertThrows(RuntimeException.class, () -> JSON.readValue(
				"{\"expectedVersion\":\"4\",\"endorsements\":[],\"addUnrecognized\":[null]}",
				ConsoleGlobalUserEndorsementsRequest.class));
		List<String> added = new ArrayList<>(List.of("FICTIONAL_ONE"));
		ConsoleGlobalUserEndorsementsRequest request = new ConsoleGlobalUserEndorsementsRequest("1", List.of(), null,
				added);
		added.add("FICTIONAL_TWO");
		assertEquals(List.of("FICTIONAL_ONE"), request.addUnrecognized());
	}

	@Test
	@DisplayName("6.52.0: more than MAX_ADDED added tokens fail validation")
	void addValidated() {
		Validator validator = validator();
		assertTrue(validator.validate(new ConsoleGlobalUserEndorsementsRequest("1", List.of(), null,
				Collections.nCopies(ConsoleGlobalUserEndorsementsRequest.MAX_ADDED, "x"))).isEmpty());
		assertEquals(1, validator.validate(new ConsoleGlobalUserEndorsementsRequest("1", List.of(), null,
				Collections.nCopies(ConsoleGlobalUserEndorsementsRequest.MAX_ADDED + 1, "x"))).size());
	}

	@Test
	@DisplayName("6.52.0: a custom token has no whitespace or invisible characters, is NFC, 1 to 50 code points, and"
			+ " never exactly a catalog id")
	void customTokenRule() {
		for (String allowed : List.of("FICTIONAL", "engineer", "Engineer", "a", "x-y_z.1", "caf\u00e9",
				"\ud83d\ude00", "\u00c5ngstr\u00f6m",
				"a\u0903", "e\u20dd", "\uff21", "a".repeat(ConsoleGlobalUserEndorsementsRequest.MAX_TOKEN_LENGTH),
				"\ud83d\ude00".repeat(ConsoleGlobalUserEndorsementsRequest.MAX_TOKEN_LENGTH))) {
			assertEquals(Optional.empty(), ConsoleGlobalUserEndorsementsRequest.customTokenRefusal(allowed), allowed);
		}
		for (String invalid : List.of("", " ", "a b", "a\tb", "a\nb", "a\u000bb", "a\fb", "a\rb", " a", "a ",
				"a\u0000b", "a\u001fb", "a\u007fb", "a\u0085b", "\ud800", "a\udc00",
				// Space separators, the no-break space included.
				"no\u00a0break", "a\u2003b", "a\u3000b", "a\u202fb",
				// Line and paragraph separators.
				"a\u2028b", "a\u2029b",
				// Format characters: zero-width, bidirectional controls, the byte-order mark, the soft hyphen.
				"a\u200bb", "a\u200db", "a\u202eb", "a\u2066b", "\ufeffa", "a\u00adb",
				// Not NFC: e and a combining acute, and the Angstrom sign (NFC is U+00C5).
				"cafe\u0301", "\u212bngstrom",
				// Hangul fillers and the braille blank, alone and inside a token.
				"\u3164", "a\u3164b", "\uffa0", "\u115f", "a\u1160b", "\u2800", "a\u2800b",
				// Default-ignorables that are not format characters: the combining grapheme joiner, variation
				// selectors (both blocks), Mongolian free variation selectors, Khmer inherent vowels, unassigned ones.
				"a\u034fb", "\u034f", "a\ufe0fb", "\ufe00", "a\udb40\udd00b", "\udb40\uddef", "a\u180bb",
				"a\u17b4b", "a\u2065b", "a\ufff0b", "a\udb40\udc00b",
				// A leading combining mark: non-spacing, enclosing, spacing.
				"\u0301", "\u0301abc", "\u20ddx", "\u0903x",
				"a".repeat(ConsoleGlobalUserEndorsementsRequest.MAX_TOKEN_LENGTH + 1))) {
			assertEquals(Optional.of(ConsoleGlobalUserWriteRefusal.Reason.INVALID_CUSTOM_ENDORSEMENT),
					ConsoleGlobalUserEndorsementsRequest.customTokenRefusal(invalid), invalid);
		}
		for (String catalog : List.of("ENGINEER", "TECH", "ENDORSE", "CONSOLE_ACCESS")) {
			assertEquals(Optional.of(ConsoleGlobalUserWriteRefusal.Reason.CUSTOM_ENDORSEMENT_IS_CATALOG),
					ConsoleGlobalUserEndorsementsRequest.customTokenRefusal(catalog), catalog);
		}
	}

	@Test
	@DisplayName("the 6.52.0 reasons round trip by their names; a 6.51.0 reader's forward binding reads them as UNKNOWN")
	void customReasons() {
		for (ConsoleGlobalUserWriteRefusal.Reason reason : List.of(
				ConsoleGlobalUserWriteRefusal.Reason.INVALID_CUSTOM_ENDORSEMENT,
				ConsoleGlobalUserWriteRefusal.Reason.CUSTOM_ENDORSEMENT_IS_CATALOG,
				ConsoleGlobalUserWriteRefusal.Reason.CONTRADICTORY_ENDORSEMENTS)) {
			assertEquals(reason.name(), reason.wire());
			ConsoleGlobalUserWriteRefusal refusal = new ConsoleGlobalUserWriteRefusal(reason, "No.");
			assertEquals(refusal, JSON.readValue(JSON.writeValueAsString(refusal), ConsoleGlobalUserWriteRefusal.class));
		}
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN,
				ConsoleGlobalUserWriteRefusal.Reason.fromWire("CUSTOM_ENDORSEMENT_SOMEDAY"));
	}
}
