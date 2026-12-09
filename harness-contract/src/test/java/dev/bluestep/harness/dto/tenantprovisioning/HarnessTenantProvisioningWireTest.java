package dev.bluestep.harness.dto.tenantprovisioning;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.json.JsonMapper;

/**
 * The 1.3.0 tenant-provisioning wire under Jackson 3: every sample binds to its record, the record writes exactly the
 * sample back, the records validate and refuse impossible states, a newer web's answer binds as UNKNOWN, and nothing on
 * the wire carries a password or prints a contact's details.
 */
class HarnessTenantProvisioningWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static final String REQUEST_ID = "7c3e9a14-2b5d-4f80-9e61-0a4d8c2f5b39";

	static final HarnessTenantProfile PROFILE = new HarnessTenantProfile("Riverbend Care West",
		"Assisted living, west campus", "support@example.com", "Pat Example", "100 Example Way, Springfield", "555-0100",
		"pat@example.com", new HarnessResellerKey(111_222L, 1L));

	static final HarnessJobPhase QUEUED_PHASE = new HarnessJobPhase("QUEUED", "Queued", 0, 10);

	static final String AT = "2026-12-08T16:00:00Z";

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_NAMESPACE, HarnessProvisioningNamespace.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SOURCE_FOUND, HarnessProvisioningSource.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SOURCE_NOT_HERE, HarnessProvisioningSource.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_USERNAME_AVAILABLE, HarnessUsernameCheck.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_USERNAME_TAKEN, HarnessUsernameCheck.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_USERNAME_INVALID, HarnessUsernameCheck.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_PREFLIGHT_CLEAR, HarnessPreflight.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_PREFLIGHT_BLOCKED, HarnessPreflight.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SUBMIT_REQUEST, HarnessProvisioningRequest.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SUBMIT_TEMPLATE_REQUEST, HarnessProvisioningRequest.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SUBMIT_ACCEPTED, HarnessProvisioningAccepted.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SUBMIT_ALREADY_ACCEPTED, HarnessProvisioningAccepted.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_SUBMIT_REFUSED, HarnessProvisioningAccepted.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_JOBS, HarnessProvisioningJobs.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_JOBS_FINALIZED, HarnessProvisioningJobs.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_TRASH_REQUEST, HarnessTrashRequest.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_TRASH_TRASHED, HarnessTrashOutcome.class),
		new Sample(HarnessWireSamples.TENANT_PROVISIONING_TRASH_REFUSED, HarnessTrashOutcome.class));

	static HarnessProvisioningJob job(HarnessJobState state, List<String> startedAt, boolean stale, List<String> finishedAt,
			List<HarnessJobFailure> failure, List<HarnessJobWarning> warnings) {
		return new HarnessProvisioningJob(REQUEST_ID, HarnessProvisioningKind.WHOLE_COPY, "U9000000000003",
			List.of("U9000000000001"), state, QUEUED_PHASE, List.of(), AT, startedAt, List.of(), stale, AT, finishedAt,
			failure, warnings);
	}

	static HarnessProvisioningRequest request(HarnessProvisioningKind kind, List<String> source, List<Long> units,
			List<String> repos) {
		return new HarnessProvisioningRequest(REQUEST_ID, kind, new HarnessActingUser(222_222L, 4242L), "Sam Rivera",
			"U9000000000003", source, units, repos, PROFILE, new HarnessTenantDomain("riverbend-west", "bluestep.net"),
			new HarnessBootstrapAdministrator(HarnessBootstrapAdministrator.DEFAULT_USERNAME));
	}

	@Test
	void everySampleBindsRoundTripsAndValidates() {
		for (Sample sample : SAMPLES) {
			Object bound = MAPPER.readValue(sample.wire().json(), sample.type());
			assertThat(MAPPER.readTree(MAPPER.writeValueAsString(bound))).as(sample.wire().name())
				.isEqualTo(MAPPER.readTree(sample.wire().json()));
			assertThat(VALIDATOR.validate(bound)).as(sample.wire().name()).isEmpty();
		}
	}

	@Test
	void theSamplesSayWhatTheirNamesSay() {
		HarnessProvisioningSource found = MAPPER.readValue(HarnessWireSamples.TENANT_PROVISIONING_SOURCE_FOUND.json(),
			HarnessProvisioningSource.class);
		assertThat(found.profile()).containsExactly(PROFILE);
		assertThat(found.units().get(1).parentSeqnum()).containsExactly(5001L);
		HarnessProvisioningRequest selective = MAPPER.readValue(
			HarnessWireSamples.TENANT_PROVISIONING_SUBMIT_REQUEST.json(), HarnessProvisioningRequest.class);
		assertThat(selective.kind()).isEqualTo(HarnessProvisioningKind.SELECTIVE_COPY);
		assertThat(selective.actingUser().tenantSeqnum()).isEqualTo(-4242L);
		assertThat(selective.domain().host()).isEqualTo("riverbend-west.bluestep.net");
		assertThat(selective.bootstrapAdministrator().username()).isEqualTo("administrator");
		HarnessProvisioningJobs jobs = MAPPER.readValue(HarnessWireSamples.TENANT_PROVISIONING_JOBS.json(),
			HarnessProvisioningJobs.class);
		assertThat(jobs.jobs()).extracting(HarnessProvisioningJob::state)
			.containsExactly(HarnessJobState.RUNNING, HarnessJobState.FAILED);
		assertThat(jobs.jobs().get(1).failure().get(0).code()).isEqualTo(HarnessJobFailureCode.DISK_SPACE_SHORT);
		assertThat(jobs.absent()).hasSize(1);
		HarnessPreflight clear = MAPPER.readValue(HarnessWireSamples.TENANT_PROVISIONING_PREFLIGHT_CLEAR.json(),
			HarnessPreflight.class);
		HarnessPreflightCheck large = clear.checks().get(5);
		assertThat(large.code()).isEqualTo(HarnessPreflightCheckCode.LARGE_FILES);
		assertThat(large.files()).hasSize(2);
		assertThat(large.filesTotal()).isEqualTo(3);
		assertThat(clear.checks()).extracting(HarnessPreflightCheck::code)
			.containsExactly(HarnessPreflightCheckCode.SOURCE_REACHABLE, HarnessPreflightCheckCode.SOURCE_DATABASE_VERSION,
				HarnessPreflightCheckCode.SOURCE_SCHEMA_VERSION, HarnessPreflightCheckCode.DISK_SPACE,
				HarnessPreflightCheckCode.CROSS_NAMESPACE, HarnessPreflightCheckCode.LARGE_FILES);
	}

	@Test
	void aNewerWebsAnswerBindsAsUnknown() {
		HarnessProvisioningJobs newer = MAPPER.readValue(HarnessWireSamples.TENANT_PROVISIONING_JOBS_NEWER_STATE.json(),
			HarnessProvisioningJobs.class);
		HarnessProvisioningJob job = newer.jobs().get(0);
		assertThat(job.kind()).isEqualTo(HarnessProvisioningKind.UNKNOWN);
		assertThat(job.state()).isEqualTo(HarnessJobState.UNKNOWN);
		assertThat(job.failure().get(0).code()).isEqualTo(HarnessJobFailureCode.UNKNOWN);
		assertThat(VALIDATOR.validate(newer)).isEmpty();
	}

	@Test
	void everyEnumBindsByExactNameOnly() {
		assertThat(HarnessJobState.fromWire("RUNNING")).isEqualTo(HarnessJobState.RUNNING);
		for (String bad : List.of("running", " RUNNING", "", "1", "PAUSED")) {
			assertThat(HarnessProvisioningRefusalCode.fromWire(bad)).as(bad).isEqualTo(HarnessProvisioningRefusalCode.UNKNOWN);
			assertThat(HarnessSourceState.fromWire(bad)).isEqualTo(HarnessSourceState.UNKNOWN);
			assertThat(HarnessUsernameState.fromWire(bad)).isEqualTo(HarnessUsernameState.UNKNOWN);
			assertThat(HarnessPreflightState.fromWire(bad)).isEqualTo(HarnessPreflightState.UNKNOWN);
			assertThat(HarnessPreflightCheckCode.fromWire(bad)).isEqualTo(HarnessPreflightCheckCode.UNKNOWN);
			assertThat(HarnessCheckVerdict.fromWire(bad)).isEqualTo(HarnessCheckVerdict.UNKNOWN);
			assertThat(HarnessProvisioningKind.fromWire(bad)).isEqualTo(HarnessProvisioningKind.UNKNOWN);
			assertThat(HarnessSubmitState.fromWire(bad)).isEqualTo(HarnessSubmitState.UNKNOWN);
			assertThat(HarnessJobState.fromWire(bad)).isEqualTo(HarnessJobState.UNKNOWN);
			assertThat(HarnessJobFailureCode.fromWire(bad)).isEqualTo(HarnessJobFailureCode.UNKNOWN);
			assertThat(HarnessJobWarningCode.fromWire(bad)).isEqualTo(HarnessJobWarningCode.UNKNOWN);
			assertThat(HarnessTrashState.fromWire(bad)).isEqualTo(HarnessTrashState.UNKNOWN);
		}
		assertThat(MAPPER.readValue("{\"code\":\"NEWER\",\"message\":\"m\"}", HarnessProvisioningRefusal.class).code())
			.isEqualTo(HarnessProvisioningRefusalCode.UNKNOWN);
	}

	@Test
	void noRecordCarriesAPasswordAndNoSampleMentionsOne() {
		List<Class<?>> records = new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
			.importPackages("dev.bluestep.harness.dto.tenantprovisioning").stream().map(JavaClass::reflect)
			.filter(Class::isRecord).<Class<?>>map(type -> type).toList();
		assertThat(records).hasSizeGreaterThanOrEqualTo(20);
		for (Class<?> record : records) {
			for (RecordComponent component : record.getRecordComponents()) {
				String name = component.getName().toLowerCase(Locale.ROOT);
				assertThat(name).as(record.getSimpleName()).doesNotContain("password").doesNotContain("secret");
			}
		}
		for (HarnessWireSamples sample : HarnessWireSamples.values()) {
			if (sample.name().startsWith("TENANT_PROVISIONING_")) {
				assertThat(sample.json().toLowerCase(Locale.ROOT)).as(sample.name()).doesNotContain("password");
			}
		}
	}

	@Test
	void aProfilePrintsNoContactDetails() {
		String printed = PROFILE.toString();
		for (String hidden : List.of("support@example.com", "Pat Example", "100 Example Way", "555-0100", "pat@example.com")) {
			assertThat(printed).doesNotContain(hidden);
		}
		for (RecordComponent component : HarnessTenantProfile.class.getRecordComponents()) {
			assertThat(printed).contains(component.getName() + "=");
		}
		assertThat(printed).contains("Riverbend Care West");
		assertThat(request(HarnessProvisioningKind.TEMPLATE, List.of(), List.of(), List.of()).toString())
			.doesNotContain("pat@example.com");
	}

	@Test
	void aMessageIsOneLineOfPlainText() {
		assertThat(VALIDATOR.validate(new HarnessProvisioningRefusal(HarnessProvisioningRefusalCode.DOMAIN_TAKEN,
			"The host is in use."))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningRefusal(HarnessProvisioningRefusalCode.DOMAIN_TAKEN,
			"java.lang.IllegalStateException: x\n\tat myassn.Foo.bar(Foo.java:1)"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobFailure(HarnessJobFailureCode.ENGINE_FAILED, "<b>failed</b>")))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobFailure(HarnessJobFailureCode.ENGINE_FAILED,
			"x".repeat(HarnessProvisioningRefusal.MAX_MESSAGE + 1)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPreflightCheck(HarnessPreflightCheckCode.DISK_SPACE,
			HarnessCheckVerdict.FAIL, "line one\r\nline two", List.of(), 0))).isNotEmpty();
	}

	@Test
	void identifiersAndHostsHoldToTheirPatterns() {
		assertThat("7C3E9A14-2B5D-4F80-9E61-0A4D8C2F5B39".matches(HarnessPaths.REQUEST_ID_PATTERN)).isFalse();
		assertThat(REQUEST_ID.matches(HarnessPaths.REQUEST_ID_PATTERN)).isTrue();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("Riverbend", "bluestep.net"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("a".repeat(65), "bluestep.net"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("riverbend", ".bluestep.net"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("riverbend", "localhost"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("river.bend-2", "example-reseller.co.uk"))).isEmpty();
		for (String bad : List.of("a..b", "-a", "a-", ".a", "a".repeat(64))) {
			assertThat(VALIDATOR.validate(new HarnessTenantDomain(bad, "bluestep.net"))).as(bad).isNotEmpty();
		}
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("a." + "b".repeat(61), "bluestep.net")))
			.as("the site rule allows 63, the legacy association column 20").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("a." + "b".repeat(18), "bluestep.net"))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("a".repeat(HarnessTenantDomain.MAX_PREFIX + 1),
			"bluestep.net"))).isNotEmpty();
		String longSuffix = "a".repeat(63) + "." + "b".repeat(63) + "." + "c".repeat(63) + ".com";
		assertThat(longSuffix).hasSize(195);
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("x", longSuffix))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("x", "bluestep.123"))).as("an all-digit last label")
			.isNotEmpty();
		String longestSuffix = "a".repeat(63) + "." + "b".repeat(63) + "." + "c".repeat(63) + "." + "d".repeat(61);
		assertThat(VALIDATOR.validate(new HarnessTenantDomain("x", longestSuffix))).as("a host over 253").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessBootstrapAdministrator(" "))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessResellerKey(111_222L, 0L))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningNamespace("b6p-07", ".bluestep.net", true, 17))).isNotEmpty();
	}

	@Test
	void aRequestsKindAgreesWithItsSourceAndUnits() {
		List<String> source = List.of("U9000000000001");
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.TEMPLATE, List.of(), List.of(), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.WHOLE_COPY, source, List.of(), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.SELECTIVE_COPY, source, List.of(5001L),
			List.of("repo")))).isEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.TEMPLATE, source, List.of(), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.WHOLE_COPY, List.of(), List.of(), List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.WHOLE_COPY, source, List.of(5001L), List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.WHOLE_COPY, source, List.of(), List.of("repo"))))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.SELECTIVE_COPY, source, List.of(), List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.SELECTIVE_COPY, source, List.of(5001L, 5001L),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.UNKNOWN, List.of(), List.of(), List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.WHOLE_COPY, List.of("U9000000000003"), List.of(),
			List.of()))).as("the source is the new tenant").isNotEmpty();
		List<Long> tooMany = new ArrayList<>();
		for (long seqnum = 1; seqnum <= HarnessProvisioningRequest.MAX_UNITS + 1; seqnum++) {
			tooMany.add(seqnum);
		}
		assertThat(VALIDATOR.validate(request(HarnessProvisioningKind.SELECTIVE_COPY, source, tooMany, List.of())))
			.isNotEmpty();
	}

	@Test
	void aRequestsProfileIsComplete() {
		HarnessTenantProfile noPhone = new HarnessTenantProfile("Riverbend", "", "s@example.com", "Pat", "1 Way", " ",
			"p@example.com", new HarnessResellerKey(111_222L, 1L));
		assertThat(noPhone.isComplete()).isFalse();
		assertThat(VALIDATOR.validate(new HarnessProvisioningRequest(REQUEST_ID, HarnessProvisioningKind.TEMPLATE,
			new HarnessActingUser(222_222L, 4242L), "Sam", "U9000000000003", List.of(), List.of(), List.of(), noPhone,
			new HarnessTenantDomain("riverbend", "bluestep.net"), new HarnessBootstrapAdministrator("administrator"))))
			.isNotEmpty();
		assertThat(new HarnessTenantProfile("R", "", "s@example.com", "Pat", "1 Way", "555", "p@example.com",
			new HarnessResellerKey(111_222L, 1L)).isComplete()).isTrue();
		String supplementary = "x".repeat(HarnessTenantProfile.MAX_NAME - 1) + "\uD83D\uDE00";
		assertThat(supplementary).hasSize(HarnessTenantProfile.MAX_NAME + 1);
		assertThat(VALIDATOR.validate(new HarnessTenantProfile(supplementary, "", "", "", "", "", "",
			new HarnessResellerKey(111_222L, 1L)))).as("100 code points fit").isEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantProfile("x".repeat(HarnessTenantProfile.MAX_NAME + 1), "", "", "",
			"", "", "", new HarnessResellerKey(111_222L, 1L)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTenantProfile("R", "", "", "", "",
			"1".repeat(HarnessTenantProfile.MAX_CONTACT_PHONE + 1), "", new HarnessResellerKey(111_222L, 1L)))).isNotEmpty();
	}

	@Test
	void answersRefuseImpossibleStates() {
		HarnessProvisioningRefusal why = new HarnessProvisioningRefusal(HarnessProvisioningRefusalCode.SOURCE_ABSENT, "m");
		assertThat(VALIDATOR.validate(new HarnessProvisioningSource("U1", HarnessSourceState.FOUND, List.of(), List.of(),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningSource("U1", HarnessSourceState.REFUSED, List.of(PROFILE),
			List.of(), List.of(why)))).isNotEmpty();
		HarnessSourceUnit unit = new HarnessSourceUnit(5, "u", List.of());
		assertThat(VALIDATOR.validate(new HarnessProvisioningSource("U1", HarnessSourceState.FOUND, List.of(PROFILE),
			List.of(unit, unit), List.of()))).as("a unit listed twice").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSourceUnit(5, "u", List.of(5L)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessUsernameCheck("a", List.of(), HarnessUsernameState.REFUSED, List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessUsernameCheck("a", List.of(), HarnessUsernameState.TAKEN, List.of(why))))
			.isNotEmpty();
		HarnessPreflightCheck fail = new HarnessPreflightCheck(HarnessPreflightCheckCode.DISK_SPACE,
			HarnessCheckVerdict.FAIL, "m", List.of(), 0);
		assertThat(VALIDATOR.validate(new HarnessPreflight(List.of(), HarnessPreflightState.CLEAR, List.of(fail),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPreflight(List.of(), HarnessPreflightState.BLOCKED, List.of(),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPreflight(List.of(), HarnessPreflightState.BLOCKED, List.of(fail, fail),
			List.of()))).as("a check listed twice").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPreflightCheck(HarnessPreflightCheckCode.DISK_SPACE,
			HarnessCheckVerdict.PASS, "m", List.of("f"), 1))).as("files on another check").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPreflightCheck(HarnessPreflightCheckCode.LARGE_FILES,
			HarnessCheckVerdict.WARN, "m", List.of("a", "b"), 1))).as("more files than the total").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPreflightCheck(HarnessPreflightCheckCode.LARGE_FILES,
			HarnessCheckVerdict.WARN, "m", Collections.nCopies(HarnessPreflightCheck.MAX_FILES + 1, "f"), 900)))
			.as("more than fifty files").isNotEmpty();
		HarnessProvisioningJob queued = job(HarnessJobState.QUEUED, List.of(), false, List.of(), List.of(), List.of());
		assertThat(VALIDATOR.validate(queued)).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningAccepted(REQUEST_ID, HarnessSubmitState.ACCEPTED, List.of(),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningAccepted("2a6f0d83-5c1e-4b97-8d24-6e9b3f7a0c15",
			HarnessSubmitState.ACCEPTED, List.of(queued), List.of()))).as("another request's job").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningAccepted(REQUEST_ID, HarnessSubmitState.REFUSED,
			List.of(queued), List.of(why)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTrashOutcome(REQUEST_ID, HarnessTrashState.REFUSED, true, false,
			List.of(why)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTrashOutcome(REQUEST_ID, HarnessTrashState.TRASHED, false, false,
			List.of(why)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningJobs(List.of(queued), List.of(REQUEST_ID))))
			.as("an id answered twice").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobPhase("COPYING", "Copying", 5, 4))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobPhase("copying", "Copying", 1, 4))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobStep("Table", List.of(3), List.of(2)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobStep("Table", List.of(3), List.of()))).as("an index with no total")
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessJobStep("Resolving document file references", List.of(), List.of())))
			.as("a step named but not counted").isEmpty();
	}

	@Test
	void aJobsStateAgreesWithItsTimesFailureAndWarnings() {
		List<String> at = List.of(AT);
		HarnessJobFailure failure = new HarnessJobFailure(HarnessJobFailureCode.INTERRUPTED, "m");
		HarnessJobWarning warning = new HarnessJobWarning(HarnessJobWarningCode.FORGE_FORKS_LEFT, "m");
		assertThat(VALIDATOR.validate(job(HarnessJobState.RUNNING, at, true, List.of(), List.of(), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.FINALIZED, at, false, at, List.of(), List.of(warning)))).isEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.FAILED, at, false, at, List.of(failure), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.TRASHED, at, false, at, List.of(failure), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.QUEUED, at, false, List.of(), List.of(), List.of())))
			.as("queued yet started").isNotEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.QUEUED, List.of(), true, List.of(), List.of(), List.of())))
			.as("queued and stale").isNotEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.RUNNING, List.of(), false, List.of(), List.of(), List.of())))
			.as("running, never started").isNotEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.FAILED, at, false, at, List.of(), List.of())))
			.as("failed without a failure").isNotEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.FINALIZED, at, false, List.of(), List.of(), List.of())))
			.as("finalized, never finished").isNotEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.FINALIZED, at, true, at, List.of(), List.of())))
			.as("finalized and stale").isNotEmpty();
		assertThat(VALIDATOR.validate(job(HarnessJobState.RUNNING, at, false, List.of(), List.of(), List.of(warning))))
			.as("warnings before it finished").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningJob(REQUEST_ID, HarnessProvisioningKind.TEMPLATE,
			"U9000000000003", List.of("U9000000000001"), HarnessJobState.QUEUED, QUEUED_PHASE, List.of(), AT, List.of(),
			List.of(), false, AT, List.of(), List.of(), List.of()))).as("a template with a source").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessProvisioningJob(REQUEST_ID, HarnessProvisioningKind.WHOLE_COPY,
			"U9000000000003", List.of("U9000000000001"), HarnessJobState.QUEUED, QUEUED_PHASE, List.of(),
			"2026-12-08 16:00:00", List.of(), List.of(), false, AT, List.of(), List.of(), List.of())))
			.as("not an ISO instant").isNotEmpty();
	}

	@Test
	void listsAreCopiedAndRefuseNullElements() {
		ArrayList<String> files = new ArrayList<>(List.of("a"));
		HarnessPreflightCheck check = new HarnessPreflightCheck(HarnessPreflightCheckCode.LARGE_FILES,
			HarnessCheckVerdict.WARN, "m", files, 1);
		files.clear();
		assertThat(check.files()).hasSize(1);
		assertThatThrownBy(() -> check.files().clear()).isInstanceOf(UnsupportedOperationException.class);
		assertThatThrownBy(() -> new HarnessProvisioningJobs(List.of(), Arrays.asList((String) null)))
			.isInstanceOf(NullPointerException.class);
	}
}
