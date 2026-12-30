package dev.bluestep.global.dto.tenantprovisioning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.RecordComponent;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import dev.bluestep.global.dto.ToStringRedaction;
import dev.bluestep.global.dto.consoleglobaluser.ConsoleActor;
import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;
import dev.bluestep.global.dto.tenantaccess.ResellerKey;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** The 6.38.0 tenant-provisioning shapes web-global answers the gateway. Every fixture is fictional. */
@DisplayName("6.38.0 tenant-provisioning shapes")
class TenantProvisioningWireTest {

	private static final ObjectMapper JSON = JsonMapper.builder()
			.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
			.build();

	private static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
			.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	private static final OffsetDateTime AT = OffsetDateTime.of(2026, 12, 8, 16, 0, 0, 0, ZoneOffset.UTC);

	private static final String EMAIL = "pat@example.com";

	private static final TenantProvisioningProfile PROFILE = new TenantProvisioningProfile("Riverbend Care West",
			"Assisted living", "support@example.com", "Pat Example", "100 Example Way", "555-0100", EMAIL,
			new ResellerKey(111_222L, 1L));

	private static final TenantProvisioningAdministratorInput ADMIN = new TenantProvisioningAdministratorInput(
			"Jordan Example", "jordan@example.com", null);

	static TenantProvisioningRequest request(String source, List<Long> units, List<String> repos) {
		return new TenantProvisioningRequest("idem-1", "b6p-07", source, units, repos, PROFILE, "Riverbend-West", ADMIN,
				null);
	}

	static TenantProvisioningJob job() {
		return new TenantProvisioningJob("7c3e9a14-2b5d-4f80-9e61-0a4d8c2f5b39", TenantProvisioningKind.SELECTIVE_COPY,
				TenantProvisioningJobState.RUNNING, "U9000000000003", "Riverbend Care West",
				"riverbend-west.bluestep.net", "b6p-07", "U9000000000001", 2,
				new TenantProvisioningPhase("DATA_COPY", "Copying data", 3, 10),
				new TenantProvisioningStep("Copying table 41 of 212", 40, 212), AT, false, AT, null, List.of(),
				new TenantProvisioningAdministrator("Jordan Example", "jordan@example.com",
						TenantProvisioningAdministratorOutcome.PENDING, null, null),
				AT, new ConsoleActor(new GlobalUserKey(222_222L, 4242L), "Sam Rivera"), AT, null, false);
	}

	private static <T> T roundTrip(T value, Class<T> type) {
		T read = JSON.readValue(JSON.writeValueAsString(value), type);
		assertEquals(value, read);
		return read;
	}

	@Test
	void everyShapeRoundTrips() {
		roundTrip(job(), TenantProvisioningJob.class);
		roundTrip(new TenantProvisioningJobs(List.of(job())), TenantProvisioningJobs.class);
		roundTrip(request("U9000000000001", List.of(5001L), List.of("b6p-shared-forms")), TenantProvisioningRequest.class);
		roundTrip(request(null, List.of(), List.of()), TenantProvisioningRequest.class);
		roundTrip(new TenantProvisioningNamespaces(List.of(new TenantProvisioningNamespace("b6p-07", true, true, null,
				"bluestep.net", 17), new TenantProvisioningNamespace("b6p-17", false, false, new TenantProvisioningReason(
						TenantProvisioningReasonCode.NAMESPACE_UNAVAILABLE, "b6p-17 does not answer."), null, null))),
				TenantProvisioningNamespaces.class);
		roundTrip(new TenantProvisioningSource("U9000000000001", true, List.of(), List.of(
				new TenantProvisioningSourceUnit(5001L, "West campus", null),
				new TenantProvisioningSourceUnit(5002L, "Memory care", 5001L)), PROFILE), TenantProvisioningSource.class);
		roundTrip(new TenantProvisioningDomainCheck("riverbend-west.bluestep.net", false, new TenantProvisioningReason(
				TenantProvisioningReasonCode.DOMAIN_RESERVED, "riverbend-west is reserved.")),
				TenantProvisioningDomainCheck.class);
		roundTrip(new TenantProvisioningUsernameCheck("administrator", true, null), TenantProvisioningUsernameCheck.class);
		roundTrip(new TenantProvisioningInviteeCheck(TenantProvisioningInviteeOutcome.GRANT, null),
				TenantProvisioningInviteeCheck.class);
		roundTrip(new TenantProvisioningInviteeCheckRequest(EMAIL), TenantProvisioningInviteeCheckRequest.class);
		roundTrip(new TenantProvisioningPreflight(true, List.of(new TenantProvisioningCheck("LARGE_FILES",
				TenantProvisioningCheckVerdict.WARN, "3 large files.", List.of("a.mp4", "b.zip"), 3)),
				new TenantProvisioningDiskSpace(1L, 0L, 2L, 30L, 40L)), TenantProvisioningPreflight.class);
		roundTrip(new TenantProvisioningRefusal(TenantProvisioningRefusal.Reason.INVALID_REQUEST, "m", "domainPrefix",
				null), TenantProvisioningRefusal.class);
	}

	@Test
	@DisplayName("6.64.0: a request for no tenant request writes the JSON 6.38.0 wrote, and one for a request names it")
	void theTenantRequestIsLeftOutWhenAbsent() {
		TenantProvisioningRequest plain = request(null, List.of(), List.of());
		// The members and their order are web-global's digest of a repeated submit: neither may move.
		assertEquals(List.of("idempotencyKey", "namespace", "source", "unitSeqnums", "generalRepos", "profile",
				"domainPrefix", "administrator", "bootstrapUsername"),
				List.copyOf(JSON.readTree(JSON.writeValueAsString(plain)).propertyNames()));
		assertTrue(plain.optTenantRequestId().isEmpty());

		String id = "7c3e9a14-2b5d-4f80-9e61-0a4d8c2f5b39";
		TenantProvisioningRequest asked = asked(id);
		roundTrip(asked, TenantProvisioningRequest.class);
		assertTrue(JSON.writeValueAsString(asked).endsWith(",\"tenantRequestId\":\"" + id + "\"}"));
		assertTrue(VALIDATOR.validate(asked).isEmpty());
		for (String bad : List.of("", "tr-1", id.toUpperCase(Locale.ROOT), id + "0")) {
			assertFalse(VALIDATOR.validate(asked(bad)).isEmpty(), bad);
		}
		assertEquals(404, TenantProvisioningRefusal.Reason.REQUEST_NOT_FOUND.status());
		assertEquals(409, TenantProvisioningRefusal.Reason.REQUEST_NOT_OPEN.status());
		assertEquals(422, TenantProvisioningRefusal.Reason.STARTING_POINT_UNAVAILABLE.status());
	}

	private static TenantProvisioningRequest asked(String tenantRequestId) {
		return new TenantProvisioningRequest("idem-1", "b6p-07", null, List.of(), List.of(), PROFILE, "riverbend", ADMIN,
				null, tenantRequestId);
	}

	@Test
	void theJobCarriesExactlyItsMembers() {
		Set<String> names = Set.copyOf(JSON.readTree(JSON.writeValueAsString(job())).propertyNames());
		assertEquals(Set.of("id", "kind", "state", "tenantId", "name", "host", "namespace", "source", "unitCount",
				"phase", "step", "heartbeatAt", "stale", "lastAnswerAt", "failure", "warnings", "administrator",
				"createdAt", "createdBy", "queuedAt", "finishedAt", "trashable"), names);
	}

	@Test
	void aNewerValueBindsAsUnknown() {
		assertEquals(TenantProvisioningRefusal.Reason.UNKNOWN,
				JSON.readValue("{\"reason\":\"NEWER\",\"message\":\"m\"}", TenantProvisioningRefusal.class).reason());
		assertEquals(TenantProvisioningReasonCode.UNKNOWN,
				JSON.readValue("{\"code\":\"NEWER\",\"message\":\"m\"}", TenantProvisioningReason.class).code());
		for (String bad : List.of("running", " RUNNING", "", "PAUSED")) {
			assertEquals(TenantProvisioningJobState.UNKNOWN, TenantProvisioningJobState.fromWire(bad));
			assertEquals(TenantProvisioningKind.UNKNOWN, TenantProvisioningKind.fromWire(bad));
			assertEquals(TenantProvisioningAdministratorOutcome.UNKNOWN, TenantProvisioningAdministratorOutcome.fromWire(bad));
			assertEquals(TenantProvisioningInviteeOutcome.UNKNOWN, TenantProvisioningInviteeOutcome.fromWire(bad));
			assertEquals(TenantProvisioningCheckVerdict.UNKNOWN, TenantProvisioningCheckVerdict.fromWire(bad));
		}
		assertEquals(TenantProvisioningJobState.RUNNING, TenantProvisioningJobState.fromWire("RUNNING"));
		assertEquals(503, TenantProvisioningRefusal.Reason.UNKNOWN.status());
		assertEquals(409, TenantProvisioningRefusal.Reason.JOB_RUNNING.status());
		assertEquals(404, TenantProvisioningRefusal.Reason.SOURCE_NOT_FOUND.status());
		assertEquals(422, TenantProvisioningRefusal.Reason.DOMAIN_RESERVED.status());
		assertEquals(403, TenantProvisioningRefusal.Reason.STEP_UP_REQUIRED.status());
	}

	@Test
	void addressesAndContactDetailsPrintRedacted() {
		ToStringRedaction.assertRedacts(PROFILE, "contactEmail", EMAIL);
		assertFalse(PROFILE.toString().contains("555-0100"));
		assertFalse(PROFILE.toString().contains("100 Example Way"));
		ToStringRedaction.assertRedacts(ADMIN, "email", "jordan@example.com");
		ToStringRedaction.assertRedacts(new TenantProvisioningInviteeCheckRequest(EMAIL), "email", EMAIL);
		ToStringRedaction.assertRedacts(job().administrator(), "email", "jordan@example.com");
		String request = request("U9000000000001", List.of(5001L), List.of()).toString();
		assertFalse(request.contains(EMAIL));
		assertFalse(request.contains("jordan@example.com"));
		assertFalse(job().toString().contains("jordan@example.com"));
	}

	@Test
	void noShapeCarriesAPassword() {
		for (Class<?> type : List.of(TenantProvisioningRequest.class, TenantProvisioningProfile.class,
				TenantProvisioningAdministratorInput.class, TenantProvisioningJob.class,
				TenantProvisioningAdministrator.class)) {
			for (RecordComponent component : type.getRecordComponents()) {
				assertFalse(component.getName().toLowerCase(Locale.ROOT).contains("password"),
						type.getSimpleName() + "." + component.getName());
			}
		}
	}

	@Test
	void aRequestHoldsToItsRules() {
		assertTrue(VALIDATOR.validate(request("U9000000000001", List.of(5001L), List.of("repo"))).isEmpty());
		assertTrue(VALIDATOR.validate(request("U9000000000001", List.of(), List.of())).isEmpty());
		assertTrue(VALIDATOR.validate(request(null, List.of(), List.of())).isEmpty());
		assertFalse(VALIDATOR.validate(request(null, List.of(5001L), List.of())).isEmpty(), "units with no source");
		assertFalse(VALIDATOR.validate(request("U9000000000001", List.of(), List.of("repo"))).isEmpty(),
				"repositories with no units");
		assertFalse(VALIDATOR.validate(request("U9000000000001", List.of(5001L, 5001L), List.of())).isEmpty());
		assertFalse(VALIDATOR.validate(request("schema_u1", List.of(), List.of())).isEmpty(), "a schema name, not an id");
		assertFalse(VALIDATOR.validate(new TenantProvisioningRequest("idem-1", "b6p-07", null, List.of(), List.of(),
				PROFILE, "river west", ADMIN, null)).isEmpty(), "a space in the prefix");
		assertFalse(VALIDATOR.validate(new TenantProvisioningRequest("idem-1", "b6p-07", null, List.of(), List.of(),
				PROFILE, "riverbend", ADMIN, "")).isEmpty(), "an empty username");
		TenantProvisioningProfile noContact = new TenantProvisioningProfile("R", "", "s@example.com", " ", "1 Way", "555",
				EMAIL, new ResellerKey(111_222L, 1L));
		assertFalse(noContact.complete());
		assertFalse(VALIDATOR.validate(new TenantProvisioningRequest("idem-1", "b6p-07", null, List.of(), List.of(),
				noContact, "riverbend", ADMIN, null)).isEmpty(), "an incomplete profile");
		assertFalse(VALIDATOR.validate(new TenantProvisioningAdministratorInput("Jordan", " ", null)).isEmpty());
		assertTrue(VALIDATOR.validate(new TenantProvisioningRequest("idem-1", "b6p-07", null, List.of(), List.of(),
				PROFILE, "A".repeat(TenantProvisioningRequest.MAX_DOMAIN_PREFIX), ADMIN, null)).isEmpty());
		for (String bad : List.of("a..b", "-a", "a".repeat(TenantProvisioningRequest.MAX_DOMAIN_PREFIX + 1))) {
			assertFalse(VALIDATOR.validate(new TenantProvisioningRequest("idem-1", "b6p-07", null, List.of(), List.of(),
					PROFILE, bad, ADMIN, null)).isEmpty(), bad);
		}
		String supplementary = "x".repeat(TenantProvisioningProfile.MAX_NAME - 1) + "\uD83D\uDE00";
		assertTrue(VALIDATOR.validate(new TenantProvisioningProfile(supplementary, "", "", "", "", "", "",
				new ResellerKey(111_222L, 1L))).isEmpty(), "100 code points fit");
		assertFalse(VALIDATOR.validate(new TenantProvisioningProfile(supplementary + "x", "", "", "", "", "", "",
				new ResellerKey(111_222L, 1L))).isEmpty());
	}
}
