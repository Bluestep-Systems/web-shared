package dev.bluestep.harness.dto.packagepromotion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.json.JsonMapper;

/**
 * The 1.2.0 package-promotion wire under Jackson 3: every sample binds to its record, the record writes exactly the
 * sample back, the records validate, identifiers are typed, and a state binds by exact name only.
 */
class HarnessPackagePromotionWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_PREPARE_REQUEST, HarnessPrepareRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_PREPARE_READY, HarnessPrepareOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_PREPARE_REFUSED, HarnessPrepareOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_ASSIGN_ALT_IDS_REQUEST, HarnessAssignAltIdsRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_ASSIGN_ALT_IDS_OUTCOME, HarnessAssignAltIdsOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_TEST_REQUEST, HarnessTestRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_TEST_PASSED, HarnessTestOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_TEST_FAILED, HarnessTestOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_COMMIT_REQUEST, HarnessCommitRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_COMMIT_COMMITTED, HarnessCommitOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_COMMIT_REFUSED, HarnessCommitOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_FINISH_REQUEST, HarnessFinishRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_FINISH_FINISHED, HarnessFinishOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_COMMITTED, HarnessPromotionStatus.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_NOT_STARTED, HarnessPromotionStatus.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_PREPARE_ALT_IDS_MISSING, HarnessPrepareOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_ASSIGN_ALT_IDS_NOTHING_MISSING, HarnessAssignAltIdsOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_ADOPTED, HarnessPromotionStatus.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_TENANT_ABSENT, HarnessPromotionStatus.class),
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_SCRIPT_ABSENT, HarnessPromotionStatus.class));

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
	void identifiersAreTyped() {
		HarnessCommitRequest commit = MAPPER.readValue(HarnessWireSamples.PACKAGE_PROMOTION_COMMIT_REQUEST.json(),
			HarnessCommitRequest.class);
		assertThat(commit.actingUser()).isEqualTo(new HarnessActingUser(222_222L, 4242L));
		assertThat(commit.actingUser().tenantSeqnum()).isEqualTo(-4242L);
		assertThat(commit.script()).isEqualTo(new HarnessObjectRef(530_021L, 46_479L));
		assertThat(commit.expectedMasterHead().value()).isEqualTo("a".repeat(40));
		HarnessFinishRequest finish = MAPPER.readValue(HarnessWireSamples.PACKAGE_PROMOTION_FINISH_REQUEST.json(),
			HarnessFinishRequest.class);
		assertThat(finish.repoName().value()).isEqualTo("b6p-audit-api-v2");
	}

	@Test
	void aMalformedIdentifierIsRefused() {
		assertThatThrownBy(() -> new HarnessCommitSha("abc")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessCommitSha("A".repeat(40))).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessRepoName("marketplace-x")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessRepoName("b6p-")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessAltId(" ")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void anActingUserMustBeAKeyWithAPositiveSeqnum() {
		assertThat(VALIDATOR.validate(new HarnessActingUser(222_222L, 0L))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessActingUser(222_222L, 7L))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessFinishOutcome("u1", HarnessPromotionFinishState.FINISHED, List.of()))).isNotEmpty();
	}

	@Test
	void everyEnumBindsByExactNameOnly() {
		assertThat(HarnessPromotionStage.fromWire("FROZEN")).isEqualTo(HarnessPromotionStage.FROZEN);
		for (String bad : List.of("frozen", " FROZEN", "", "ARCHIVED")) {
			assertThat(HarnessPromotionStage.fromWire(bad)).as(bad).isEqualTo(HarnessPromotionStage.UNKNOWN);
			assertThat(HarnessPromotionRefusalCode.fromWire(bad)).as(bad).isEqualTo(HarnessPromotionRefusalCode.UNKNOWN);
			assertThat(HarnessPromotionPrepareState.fromWire(bad)).isEqualTo(HarnessPromotionPrepareState.UNKNOWN);
			assertThat(HarnessPromotionTestState.fromWire(bad)).isEqualTo(HarnessPromotionTestState.UNKNOWN);
			assertThat(HarnessPromotionCommitState.fromWire(bad)).isEqualTo(HarnessPromotionCommitState.UNKNOWN);
			assertThat(HarnessPromotionFinishState.fromWire(bad)).isEqualTo(HarnessPromotionFinishState.UNKNOWN);
		}
		assertThat(MAPPER.readValue("{\"code\":\"NEWER\",\"message\":\"m\"}", HarnessPromotionRefusal.class).code())
			.isEqualTo(HarnessPromotionRefusalCode.UNKNOWN);
	}

	@Test
	void aMalformedExpectedMasterHeadFailsBindingOfOtherwiseValidRequest() {
		String valid = HarnessWireSamples.PACKAGE_PROMOTION_COMMIT_REQUEST.json();
		assertThat(MAPPER.readValue(valid, HarnessCommitRequest.class)).isNotNull();
		String bad = valid.replace("a".repeat(40), "zz");
		assertThat(bad).isNotEqualTo(valid);
		assertThatThrownBy(() -> MAPPER.readValue(bad, HarnessCommitRequest.class)).hasMessageContaining("commit sha");
	}

	@Test
	void aRepoNameMirrorsTheGatewayRule() {
		for (String good : List.of("b6p-a", "b6p-audit-api-v2", "b6p-a.b_c-d", "b6p-" + "a".repeat(96))) {
			assertThat(new HarnessRepoName(good).value()).isEqualTo(good);
		}
		for (String bad : List.of("b6p-", "b6p-A", "b6p-FID-EXAMPLE-1", "b6p-a-", "b6p-a.", "b6p-a..b", "b6p-a.git",
				"b6p-a.wiki", "b6p-a.rss", "b6p-a.atom", "b6p-" + "a".repeat(97), "x6p-a", "b6p-a b")) {
			assertThatThrownBy(() -> new HarnessRepoName(bad)).as(bad).isInstanceOf(IllegalArgumentException.class);
			assertThat(bad.matches(HarnessRepoName.PATTERN)).as(bad).isFalse();
		}
	}

	@Test
	void anAltIdIsHeldToStorageAndControlCharacters() {
		assertThat(new HarnessAltId("a".repeat(500)).value()).hasSize(500);
		assertThatThrownBy(() -> new HarnessAltId("a".repeat(501))).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessAltId("a\nb")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessAltId("a\u0000b")).isInstanceOf(IllegalArgumentException.class);
		assertThat(VALIDATOR.validate(MAPPER.readValue("\"x\"", HarnessAltId.class))).isEmpty();
	}

	@Test
	void theProposedNameNormalizesTheAltId() {
		assertThat(HarnessRepoName.proposedFor(new HarnessAltId("Audit API/v2")).orElseThrow().value()).isEqualTo("b6p-audit-api-v2");
		assertThat(HarnessRepoName.proposedFor(new HarnessAltId("  --Foo__Bar..git--")).orElseThrow().value())
			.isEqualTo("b6p-foo-bar-git");
		String capped = HarnessRepoName.proposedFor(new HarnessAltId("ab-".repeat(100))).orElseThrow().value();
		assertThat(capped).hasSizeLessThanOrEqualTo(100).startsWith("b6p-").doesNotEndWith("-");
		assertThat(new HarnessRepoName(capped)).isNotNull();
		assertThat(HarnessRepoName.proposedFor(new HarnessAltId("///"))).isEmpty();
		assertThat(HarnessRepoName.proposedFor(new HarnessAltId("\u00e9\u00e8"))).isEmpty();
	}

	@Test
	void statusReportsAbsence() {
		var absent = MAPPER.readValue(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_TENANT_ABSENT.json(),
			HarnessPromotionStatus.class);
		assertThat(absent.stage()).isEqualTo(HarnessPromotionStage.TENANT_ABSENT);
		assertThat(MAPPER.readValue(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_SCRIPT_ABSENT.json(),
			HarnessPromotionStatus.class).stage()).isEqualTo(HarnessPromotionStage.SCRIPT_ABSENT);
		assertThat(VALIDATOR.validate(new HarnessPromotionStatus("U1", HarnessPromotionStage.SCRIPT_ABSENT, List.of(),
			List.of(), true))).isNotEmpty();
	}

	@Test
	void outcomesRefuseImpossibleStatesAndNullElements() {
		HarnessCommitSha sha = new HarnessCommitSha("c".repeat(40));
		HarnessPromotionRefusal why = new HarnessPromotionRefusal(HarnessPromotionRefusalCode.UNPUBLISHED, "m");
		assertThat(VALIDATOR.validate(new HarnessCommitOutcome("U1", HarnessPromotionCommitState.COMMITTED, List.of(),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessCommitOutcome("U1", HarnessPromotionCommitState.COMMITTED,
			List.of(sha, sha), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessCommitOutcome("U1", HarnessPromotionCommitState.COMMITTED, List.of(sha),
			List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessCommitOutcome("U1", HarnessPromotionCommitState.REFUSED, List.of(),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPrepareOutcome("U1", HarnessPromotionPrepareState.READY, List.of(), "",
			List.of(), List.of(), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessAssignAltIdsOutcome("U1", HarnessAssignAltIdsState.ASSIGNED, List.of(),
			List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessAssignAltIdsOutcome("U1", HarnessAssignAltIdsState.REFUSED,
			List.of(new HarnessAssignedAltId(new HarnessObjectRef(1, 1), new HarnessAltId("x"))), List.of(why))))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessTestOutcome("U1", HarnessPromotionTestState.PASSED, List.of(why))))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessFinishOutcome("U1", HarnessPromotionFinishState.REFUSED, List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPromotionStatus("U1", HarnessPromotionStage.COMMITTED, List.of(),
			List.of(), true))).isNotEmpty();
		assertThatThrownBy(() -> new HarnessCommitOutcome("U1", HarnessPromotionCommitState.COMMITTED,
			java.util.Arrays.asList((HarnessCommitSha) null), List.of())).isInstanceOf(NullPointerException.class);
	}

	@Test
	void anOutcomeCopiesItsListsDefensively() {
		java.util.ArrayList<HarnessCommitSha> shas = new java.util.ArrayList<>(List.of(new HarnessCommitSha("c".repeat(40))));
		HarnessCommitOutcome outcome = new HarnessCommitOutcome("U1", HarnessPromotionCommitState.COMMITTED, shas,
			List.of());
		shas.clear();
		assertThat(outcome.commit()).hasSize(1);
		assertThatThrownBy(() -> outcome.commit().clear()).isInstanceOf(UnsupportedOperationException.class);
	}

	@Test
	void theFixtureYamlIsRealYamlWithProvidesRequiresAndOrigin() {
		HarnessPrepareOutcome ready = MAPPER.readValue(HarnessWireSamples.PACKAGE_PROMOTION_PREPARE_READY.json(),
			HarnessPrepareOutcome.class);
		assertThat(ready.proposedPackageYaml()).contains("\n").doesNotContain("\\n").contains("role: provides")
			.contains("kind: ManifestSet").contains("package:").contains("dependencies:").contains("origin: {tenant").contains("version: 0.1.0");
		assertThat(VALIDATOR.validate(new HarnessPrepareOutcome("U1", HarnessPromotionPrepareState.READY, List.of(), "name: x\n", List.of(), List.of(new HarnessCommitSha("c".repeat(40))), List.of()))).isEmpty();
		assertThat(ready.proposedName().get(0).value()).isEqualTo("b6p-audit-api-v2");
	}
}
