package dev.bluestep.global.dto.tenantrequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantprovisioning.TenantProvisioningProfile;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.64.0 tenant-request shapes (CU-1k5g91byd14). Every fixture is fictional. */
@DisplayName("6.64.0 tenant-request shapes")
class TenantRequestWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final OffsetDateTime AT = OffsetDateTime.of(2026, 12, 30, 16, 0, 0, 0, ZoneOffset.UTC);

	private static final TenantTemplateView TEMPLATE = new TenantTemplateView("assisted-living", "Assisted living",
			"For communities.", TenantTemplateAvailability.AVAILABLE, List.of("Residents"), "Communities.",
			List.of(new TenantTemplateView.Action("Admit a resident", null)),
			List.of(new TenantTemplateView.Area("Residents", "Add and find residents.")),
			List.of(new TenantTemplateView.Picture("/templates/a.png", "Residents")), "U9000000000001");

	private static final TenantRequester REQUESTER = new TenantRequester(new GlobalUserKey(222_222L, 4242L),
			"Jordan Example", "jordan.example", "jordan@example.com");

	private static TenantRequestView view() {
		return new TenantRequestView("7c3e9a14-2b5d-4f80-9e61-0a4d8c2f5b39", "Riverbend Care",
				TenantStartingPoint.TEMPLATE, TEMPLATE, "Two communities", null, null, "Call after noon",
				TenantRequestStatus.ACTIVE, AT, REQUESTER, AT, null, "0a4d8c2f-2b5d-4f80-9e61-7c3e9a145b39",
				"U9000000000003", "riverbend.bluestep.net");
	}

	private static TenantRequestCreate create() {
		return new TenantRequestCreate("Riverbend Care", TenantStartingPoint.NOT_SURE, null, null, "Home care",
				"Scheduling", "Call after noon");
	}

	private static <T> void roundTrip(T value, Class<T> type) {
		assertEquals(value, JSON.readValue(JSON.writeValueAsString(value), type));
	}

	@Test
	void everyShapeRoundTrips() {
		roundTrip(view(), TenantRequestView.class);
		roundTrip(new TenantRequestList(List.of(view())), TenantRequestList.class);
		roundTrip(new TenantTemplateList(List.of(TEMPLATE)), TenantTemplateList.class);
		roundTrip(create(), TenantRequestCreate.class);
		roundTrip(new TenantRequestDecline("Not now"), TenantRequestDecline.class);
		roundTrip(new TenantRequestDecline(null), TenantRequestDecline.class);
		roundTrip(new TenantRequestRefusal(TenantRequestRefusal.Reason.TOO_MANY_ATTEMPTS, "m", null, 60L),
				TenantRequestRefusal.class);
	}

	@Test
	void theViewCarriesExactlyItsMembers() {
		assertEquals(Set.of("id", "name", "startingPoint", "template", "useFor", "companyDoes", "helpWith", "note",
				"status", "requestedAt", "requestedBy", "decidedAt", "declineReason", "jobId", "tenantId", "host"),
				Set.copyOf(JSON.readTree(JSON.writeValueAsString(view())).propertyNames()));
	}

	@Test
	void aNewerValueBindsAsUnknown() {
		for (String bad : List.of("requested", "", "PAUSED")) {
			assertEquals(TenantRequestStatus.UNKNOWN, TenantRequestStatus.fromWire(bad));
			assertEquals(TenantStartingPoint.UNKNOWN, TenantStartingPoint.fromWire(bad));
			assertEquals(TenantTemplateAvailability.UNKNOWN, TenantTemplateAvailability.fromWire(bad));
			assertEquals(TenantRequestRefusal.Reason.UNKNOWN, TenantRequestRefusal.Reason.fromWire(bad));
		}
		assertEquals(TenantRequestStatus.SETTING_UP, TenantRequestStatus.fromWire("SETTING_UP"));
		assertEquals(TenantRequestRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"NEWER\",\"message\":\"m\"}", TenantRequestRefusal.class).reason());
		assertEquals(TenantStartingPoint.UNKNOWN,
				JSON.readValue("{\"name\":\"R\"}", TenantRequestCreate.class).startingPoint());
	}

	@Test
	void eachReasonHasItsStatus() {
		assertEquals(403, TenantRequestRefusal.Reason.NOT_PERMITTED.status());
		assertEquals(404, TenantRequestRefusal.Reason.REQUEST_NOT_FOUND.status());
		assertEquals(409, TenantRequestRefusal.Reason.REQUEST_NOT_OPEN.status());
		assertEquals(422, TenantRequestRefusal.Reason.INVALID_REQUEST.status());
		assertEquals(422, TenantRequestRefusal.Reason.TOO_MANY_OPEN_REQUESTS.status());
		assertEquals(429, TenantRequestRefusal.Reason.TOO_MANY_ATTEMPTS.status());
		assertEquals(503, TenantRequestRefusal.Reason.TENANT_REQUESTS_OFF.status());
		assertEquals(503, TenantRequestRefusal.Reason.UNKNOWN.status());
	}

	@Test
	void aRefusalLeavesAbsentMembersOffTheWire() {
		assertEquals("{\"reason\":\"REQUEST_NOT_OPEN\",\"message\":\"m\"}", JSON.writeValueAsString(
				new TenantRequestRefusal(TenantRequestRefusal.Reason.REQUEST_NOT_OPEN, "m")));
	}

	@Test
	void whatAPersonTypedPrintsRedacted() {
		ToStringRedaction.assertRedacts(create(), "name", "Riverbend Care");
		ToStringRedaction.assertRedacts(create(), "companyDoes", "Home care");
		ToStringRedaction.assertRedacts(create(), "note", "Call after noon");
		ToStringRedaction.assertRedacts(new TenantRequestDecline("Not now"), "reason", "Not now");
		ToStringRedaction.assertRedacts(REQUESTER, "email", "jordan@example.com");
		ToStringRedaction.assertRedacts(view(), "name", "Riverbend Care");
		ToStringRedaction.assertRedacts(view(), "useFor", "Two communities");
		assertFalse(view().toString().contains("jordan@example.com"));
	}

	@Test
	void aRequestedNameFitsATenants() {
		assertEquals(TenantProvisioningProfile.MAX_NAME, TenantRequestCreate.MAX_NAME);
		assertTrue(TenantRequestCreate.MAX_TEXT > 0);
	}
}
