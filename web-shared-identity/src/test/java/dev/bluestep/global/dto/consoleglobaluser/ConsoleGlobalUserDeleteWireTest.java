package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.51.0 Console delete shapes (CU-1k5g91bvd81). Every fixture is fictional. */
@DisplayName("6.51.0 console delete shapes")
class ConsoleGlobalUserDeleteWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	@Test
	@DisplayName("the request is exactly the version the Console read")
	void request() {
		ConsoleGlobalUserDeleteRequest request = new ConsoleGlobalUserDeleteRequest("4-2");
		String json = JSON.writeValueAsString(request);
		assertEquals("{\"expectedVersion\":\"4-2\"}", json);
		assertEquals(request, JSON.readValue(json, ConsoleGlobalUserDeleteRequest.class));
		assertEquals(ConsoleGlobalUserDisabledRequest.MAX_VERSION, ConsoleGlobalUserDeleteRequest.MAX_VERSION);
	}

	@Test
	@DisplayName("a request with no version does not bind")
	void requestRequiresTheVersion() {
		for (String json : new String[] {"{}", "{\"expectedVersion\":null}"}) {
			assertThrows(DatabindException.class, () -> JSON.readValue(json, ConsoleGlobalUserDeleteRequest.class),
					json);
		}
	}

	@Test
	@DisplayName("NOT_REMOVABLE binds by name, and a reason from a newer app binds UNKNOWN")
	void refusal() {
		ConsoleGlobalUserWriteRefusal refusal = JSON.readValue(
				"{\"reason\":\"NOT_REMOVABLE\",\"message\":\"This account can't be deleted.\"}",
				ConsoleGlobalUserWriteRefusal.class);
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.NOT_REMOVABLE, refusal.reason());
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN,
				ConsoleGlobalUserWriteRefusal.Reason.fromWire("REMOVED_LATER"));
	}
}
