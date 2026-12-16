package dev.bluestep.global.dto.consoleglobaluser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.globaluserinvite.GlobalUserInviteCreateRequest;
import dev.bluestep.global.dto.globaluserinvite.GlobalUserInviteOptions;
import dev.bluestep.global.dto.globaluserinvite.GlobalUserInviteRefusal;
import dev.bluestep.global.dto.globaluserinvite.InviteKindEmailDomain;
import tools.jackson.databind.DatabindException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * The true-super rename (CU-1k5g91bvqm1): 6.51.0 renamed the constants and read both names while still writing the
 * old; from 6.54.0 (CU-1k5g91bvqp1) the new name is written; from 6.55.0 (CU-1k5g91bvu2j) the old names are no longer
 * read: an old kind is refused and an old reason reads UNKNOWN.
 */
@DisplayName("true-super wire names: write and read only the new")
class TrueSuperWireNamesTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final ObjectMapper CASE_INSENSITIVE = JsonMapper.builder()
			.enable(tools.jackson.databind.MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
			.build();

	@Test
	@DisplayName("GlobalUserKind.TRUE_SUPER is written TRUE_SUPER and read by that name only")
	void kind() throws Exception {
		assertEquals("TRUE_SUPER", GlobalUserKind.TRUE_SUPER.wire());
		assertEquals("RESELLER_SUPER", GlobalUserKind.RESELLER_SUPER.wire());
		assertEquals("USER", GlobalUserKind.USER.wire());
		assertEquals("\"TRUE_SUPER\"", JSON.writeValueAsString(GlobalUserKind.TRUE_SUPER));
		assertEquals(GlobalUserKind.TRUE_SUPER, GlobalUserKind.fromWire("TRUE_SUPER"));
		assertEquals(GlobalUserKind.TRUE_SUPER, JSON.readValue("\"TRUE_SUPER\"", GlobalUserKind.class));
		for (GlobalUserKind kind : GlobalUserKind.values()) {
			assertEquals(kind.name(), kind.wire());
			assertEquals(kind, GlobalUserKind.fromWire(kind.wire()));
			assertEquals(kind, GlobalUserKind.fromWire(kind.name()));
			assertEquals(kind, JSON.readValue(JSON.writeValueAsString(kind), GlobalUserKind.class));
		}
	}

	@Test
	@DisplayName("no other spelling of a kind binds, whatever the mapper")
	void kindNearMisses() {
		for (String near : List.of("FLEET_SUPER", "true_super", "TRUE-SUPER", "TrueSuper", "fleet_super", "FLEET_SUPERS", "", " USER")) {
			assertThrows(IllegalArgumentException.class, () -> GlobalUserKind.fromWire(near), near);
			for (ObjectMapper mapper : List.of(JSON, CASE_INSENSITIVE)) {
				assertThrows(DatabindException.class, () -> mapper.readValue("\"" + near + "\"", GlobalUserKind.class),
						near);
			}
		}
	}

	@Test
	@DisplayName("the kind in a body: an invitation create and the invite options, an old kind is refused")
	void kindInBodies() throws Exception {
		GlobalUserInviteCreateRequest create = new GlobalUserInviteCreateRequest(GlobalUserKind.TRUE_SUPER, null,
				List.of(), List.of(), List.of(), 600L, null);
		String written = JSON.writeValueAsString(create);
		assertEquals("TRUE_SUPER", JSON.readTree(written).get("kind").asString());
		assertEquals(create, JSON.readValue(written, GlobalUserInviteCreateRequest.class));
		assertThrows(DatabindException.class, () -> JSON.readValue(written.replace("TRUE_SUPER", "FLEET_SUPER"),
				GlobalUserInviteCreateRequest.class));
		GlobalUserInviteOptions options = new GlobalUserInviteOptions(List.of(GlobalUserKind.values()),
				List.of(new InviteKindEmailDomain(GlobalUserKind.TRUE_SUPER, "bluestep.net")), List.of());
		String answer = JSON.writeValueAsString(options);
		assertEquals("TRUE_SUPER", JSON.readTree(answer).get("kinds").get(0).asString());
		assertEquals("TRUE_SUPER", JSON.readTree(answer).get("emailDomains").get(0).get("kind").asString());
		assertEquals(options, JSON.readValue(answer, GlobalUserInviteOptions.class));
		assertThrows(DatabindException.class, () -> JSON.readValue(answer.replace("TRUE_SUPER", "FLEET_SUPER"),
				GlobalUserInviteOptions.class));
	}

	@Test
	@DisplayName("the kind request names the new kind, and refuses the old")
	void kindRequest() throws Exception {
		ConsoleGlobalUserKindRequest request = new ConsoleGlobalUserKindRequest("4-2", GlobalUserKind.TRUE_SUPER,
				null);
		String written = JSON.writeValueAsString(request);
		assertEquals("TRUE_SUPER", JSON.readTree(written).get("kind").asString());
		assertEquals(request, JSON.readValue(written, ConsoleGlobalUserKindRequest.class));
		assertThrows(DatabindException.class, () -> JSON.readValue(written.replace("TRUE_SUPER", "FLEET_SUPER"),
				ConsoleGlobalUserKindRequest.class));
	}

	@Test
	@DisplayName("TRUE_SUPER_SIGN_IN_REQUIRED is written and read by its new name; the old name reads UNKNOWN")
	void signInRequired() throws Exception {
		ConsoleGlobalUserWriteRefusal.Reason reason = ConsoleGlobalUserWriteRefusal.Reason.TRUE_SUPER_SIGN_IN_REQUIRED;
		assertEquals("TRUE_SUPER_SIGN_IN_REQUIRED", reason.wire());
		String written = JSON.writeValueAsString(new ConsoleGlobalUserWriteRefusal(reason, "m"));
		assertEquals("TRUE_SUPER_SIGN_IN_REQUIRED", JSON.readTree(written).get("reason").asString());
		assertEquals(reason, ConsoleGlobalUserWriteRefusal.Reason.fromWire("TRUE_SUPER_SIGN_IN_REQUIRED"));
		assertEquals(reason, JSON.readValue("{\"reason\":\"TRUE_SUPER_SIGN_IN_REQUIRED\",\"message\":\"m\"}",
				ConsoleGlobalUserWriteRefusal.class).reason());
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN,
				ConsoleGlobalUserWriteRefusal.Reason.fromWire("FLEET_SUPER_SIGN_IN_REQUIRED"));
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN, JSON.readValue(
				"{\"reason\":\"FLEET_SUPER_SIGN_IN_REQUIRED\",\"message\":\"m\"}",
				ConsoleGlobalUserWriteRefusal.class).reason());
		for (ConsoleGlobalUserWriteRefusal.Reason each : ConsoleGlobalUserWriteRefusal.Reason.values()) {
			assertEquals(each.name(), each.wire());
			assertEquals(each, ConsoleGlobalUserWriteRefusal.Reason.fromWire(each.wire()));
		}
		assertEquals(ConsoleGlobalUserWriteRefusal.Reason.UNKNOWN,
				ConsoleGlobalUserWriteRefusal.Reason.fromWire("true_super_sign_in_required"));
	}

	@Test
	@DisplayName("TRUE_SUPER_SSO_UNCONFIGURED is written and read by its new name; the old name reads UNKNOWN")
	void ssoUnconfigured() throws Exception {
		GlobalUserInviteRefusal.Reason reason = GlobalUserInviteRefusal.Reason.TRUE_SUPER_SSO_UNCONFIGURED;
		assertEquals("TRUE_SUPER_SSO_UNCONFIGURED", reason.wire());
		assertEquals(503, reason.status());
		String written = JSON.writeValueAsString(new GlobalUserInviteRefusal(reason, "m"));
		assertEquals("TRUE_SUPER_SSO_UNCONFIGURED", JSON.readTree(written).get("reason").asString());
		assertEquals(reason, GlobalUserInviteRefusal.Reason.fromWire("TRUE_SUPER_SSO_UNCONFIGURED"));
		assertEquals(reason, JSON.readValue("{\"reason\":\"TRUE_SUPER_SSO_UNCONFIGURED\",\"message\":\"m\"}",
				GlobalUserInviteRefusal.class).reason());
		assertEquals(GlobalUserInviteRefusal.Reason.UNKNOWN,
				GlobalUserInviteRefusal.Reason.fromWire("FLEET_SUPER_SSO_UNCONFIGURED"));
		assertEquals(GlobalUserInviteRefusal.Reason.UNKNOWN, JSON.readValue(
				"{\"reason\":\"FLEET_SUPER_SSO_UNCONFIGURED\",\"message\":\"m\"}",
				GlobalUserInviteRefusal.class).reason());
		for (GlobalUserInviteRefusal.Reason each : GlobalUserInviteRefusal.Reason.values()) {
			assertEquals(each.name(), each.wire());
			assertEquals(each, GlobalUserInviteRefusal.Reason.fromWire(each.wire()));
		}
	}
}
