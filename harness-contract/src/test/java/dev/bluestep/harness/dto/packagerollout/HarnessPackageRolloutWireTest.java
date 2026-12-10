package dev.bluestep.harness.dto.packagerollout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.json.JsonMapper;

/**
 * The 1.5.0 package-rollout wire under Jackson 3: every sample binds to its record, the record writes exactly the
 * sample back, the records validate, identifiers are typed, an enum binds by exact name only, and a newer web's answer
 * binds as UNKNOWN.
 */
class HarnessPackageRolloutWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static final HarnessRolloutRefusal WHY = new HarnessRolloutRefusal(HarnessRolloutRefusalCode.DRIFTED, "m");

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_CHECK_REQUEST, HarnessPackageCheckRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_CHECK_PASSED, HarnessPackageCheckOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_CHECK_FAILED, HarnessPackageCheckOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_CONSUMERS, HarnessPackageConsumers.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_CONSUMERS_NONE, HarnessPackageConsumers.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_REQUEST, HarnessRolloutRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_REQUEST_SETS, HarnessRolloutRequest.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_TEST_PASSED, HarnessRolloutTestOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_TEST_REFUSED, HarnessRolloutTestOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_TEST_TENANT_REFUSED, HarnessRolloutTestOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_APPLY_APPLIED, HarnessRolloutApplyOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_APPLY_INCOMPLETE, HarnessRolloutApplyOutcome.class),
		new Sample(HarnessWireSamples.PACKAGE_ROLLOUT_APPLY_REFUSED, HarnessRolloutApplyOutcome.class));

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
		HarnessRolloutRequest request = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_REQUEST.json(),
			HarnessRolloutRequest.class);
		assertThat(request.actingUser()).isEqualTo(new HarnessActingUser(222_222L, 4242L));
		assertThat(request.pkg()).isEqualTo(new HarnessPackageName("b6p-audit-api-v2"));
		assertThat(request.commit().value()).isEqualTo("c".repeat(40));
		assertThat(request.extraTags()).containsExactly(new HarnessPackageTagAt(new HarnessPackageTag("v0.2.0"), new HarnessCommitSha("c".repeat(40))));
		assertThat(request.rolloutId()).isEqualTo(new HarnessRolloutId("push-7f3a9c"));
		assertThat(request.extraTags().get(0).tag().version()).isEqualTo(new HarnessPackageVersion("0.2.0"));
		assertThat(request.sets()).isEmpty();
		HarnessRolloutRequest named = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_REQUEST_SETS.json(),
			HarnessRolloutRequest.class);
		assertThat(named.sets()).containsExactly(new HarnessSetName("audit"), new HarnessSetName("reports"));
	}

	@Test
	void consumersCarryWhatTheGatewayFiltersOn() {
		HarnessPackageConsumers consumers = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_CONSUMERS.json(),
			HarnessPackageConsumers.class);
		assertThat(consumers.tenants()).hasSize(2);
		HarnessConsumerSet audit = consumers.tenants().get(0).sets().get(0);
		assertThat(audit.requirement()).isEqualTo(new HarnessRequirement(HarnessRequirementKind.BRANCH, "master"));
		assertThat(audit.also()).containsExactly(new HarnessRequirement(HarnessRequirementKind.RANGE, "^0.1.0"));
		assertThat(audit.lockedVersion()).containsExactly(new HarnessPackageVersion("0.1.0"));
		assertThat(audit.taken()).isEqualTo(HarnessTaken.DIRECT);
		HarnessConsumerSet reports = consumers.tenants().get(0).sets().get(1);
		assertThat(reports.requirement().kind()).isEqualTo(HarnessRequirementKind.COMMIT);
		assertThat(reports.lockedVersion()).isEmpty();
		assertThat(reports.taken()).isEqualTo(HarnessTaken.TRANSITIVE);
		assertThat(audit.lockedCommit()).isEqualTo(new HarnessCommitSha("a".repeat(40)));
		assertThat(audit.appliedAt()).isEqualTo("2026-12-01T09:30:00Z");
		assertThat(consumers.tenants().get(1).sets()).hasSize(1);
		assertThat(consumers.tenants().get(1).sets().get(0).taken()).isEqualTo(HarnessTaken.SOURCE);
		assertThat(consumers.unreadable()).hasSize(3);
		assertThat(consumers.unreadable().get(0).set()).isEmpty();
		assertThat(consumers.unreadable().get(0).reason()).isEqualTo(HarnessUnreadableReason.SCHEMA_UPDATE_UNREADABLE);
		assertThat(consumers.unreadable().get(1).set()).containsExactly(new HarnessSetName("legacy"));
		assertThat(consumers.unreadable().get(1).reason()).isEqualTo(HarnessUnreadableReason.PRE_LOCK);
		assertThat(consumers.unreadable().get(2).set()).containsExactly(new HarnessSetName("broken"));
	}

	@Test
	void aMalformedIdentifierIsRefused() {
		assertThatThrownBy(() -> new HarnessPackageTag("0.2.0")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessPackageTag("v1.2")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessPackageTag("release-1")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessPackageVersion("v1.2.3")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessPackageVersion("01.2.3")).isInstanceOf(IllegalArgumentException.class);
		assertThat(new HarnessPackageTag("v1.0.0-rc.1+build.5").version().value()).isEqualTo("1.0.0-rc.1+build.5");
		assertThatThrownBy(() -> new HarnessPlanDigest("abc")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessPlanDigest("A".repeat(64))).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessSetName(" ")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessSetName("a\nb")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessSetName("a".repeat(201))).isInstanceOf(IllegalArgumentException.class);
		assertThat(new HarnessSetName("a".repeat(200)).value()).hasSize(200);
		String bad = HarnessWireSamples.PACKAGE_ROLLOUT_REQUEST.json().replace("v0.2.0", "latest");
		assertThatThrownBy(() -> MAPPER.readValue(bad, HarnessRolloutRequest.class)).hasMessageContaining("version tag");
		for (String badName : List.of("B6p-a", "-a", "a-", "a..b", "a.git", "a.wiki", "", "a b", "a".repeat(101))) {
			assertThatThrownBy(() -> new HarnessPackageName(badName)).as(badName).isInstanceOf(IllegalArgumentException.class);
		}
		for (String good : List.of("a", "b6p-x", "audit.v2_x", "a".repeat(100))) {
			assertThat(new HarnessPackageName(good).value()).isEqualTo(good);
		}
		for (String badId : List.of("", " ", "a/b", "a".repeat(65))) {
			assertThatThrownBy(() -> new HarnessRolloutId(badId)).as(badId).isInstanceOf(IllegalArgumentException.class);
		}
	}

	@Test
	void aCommitRequirementIsAFullSha() {
		assertThat(VALIDATOR.validate(new HarnessRequirement(HarnessRequirementKind.COMMIT, "abc"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRequirement(HarnessRequirementKind.COMMIT, "a".repeat(40)))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRequirement(HarnessRequirementKind.BRANCH, "feature/x"))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRequirement(HarnessRequirementKind.BRANCH, " "))).isNotEmpty();
	}

	@Test
	void everyEnumBindsByExactNameOnly() {
		for (String bad : List.of("passed", " PASSED", "", "DEFERRED")) {
			assertThat(HarnessPackageCheckState.fromWire(bad)).as(bad).isEqualTo(HarnessPackageCheckState.UNKNOWN);
			assertThat(HarnessPackageFindingCode.fromWire(bad)).isEqualTo(HarnessPackageFindingCode.UNKNOWN);
			assertThat(HarnessRequirementKind.fromWire(bad)).isEqualTo(HarnessRequirementKind.UNKNOWN);
			assertThat(HarnessUnreadableReason.fromWire(bad)).isEqualTo(HarnessUnreadableReason.UNKNOWN);
			assertThat(HarnessTaken.fromWire(bad)).isEqualTo(HarnessTaken.UNKNOWN);
			assertThat(HarnessRolloutRefusalCode.fromWire(bad)).isEqualTo(HarnessRolloutRefusalCode.UNKNOWN);
			assertThat(HarnessRolloutVerdict.fromWire(bad)).isEqualTo(HarnessRolloutVerdict.UNKNOWN);
			assertThat(HarnessRolloutTestState.fromWire(bad)).isEqualTo(HarnessRolloutTestState.UNKNOWN);
			assertThat(HarnessRolloutApplyVerdict.fromWire(bad)).isEqualTo(HarnessRolloutApplyVerdict.UNKNOWN);
			assertThat(HarnessRolloutApplyState.fromWire(bad)).isEqualTo(HarnessRolloutApplyState.UNKNOWN);
		}
		assertThat(HarnessRolloutRefusalCode.fromWire("DRIFTED")).isEqualTo(HarnessRolloutRefusalCode.DRIFTED);
		assertThat(MAPPER.readValue("{\"code\":\"NEWER\",\"message\":\"m\"}", HarnessRolloutRefusal.class).code())
			.isEqualTo(HarnessRolloutRefusalCode.UNKNOWN);
		assertThat(MAPPER.readValue("{\"code\":\"NEWER\",\"message\":\"m\",\"path\":[]}", HarnessPackageFinding.class).code())
			.isEqualTo(HarnessPackageFindingCode.UNKNOWN);
	}

	@Test
	void aNewerWebsAnswerBindsAsUnknownAndStillValidates() {
		HarnessRolloutTestOutcome newer = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_TEST_NEWER_STATE.json(),
			HarnessRolloutTestOutcome.class);
		assertThat(newer.state()).isEqualTo(HarnessRolloutTestState.UNKNOWN);
		assertThat(newer.refusals().get(0).code()).isEqualTo(HarnessRolloutRefusalCode.UNKNOWN);
		assertThat(newer.sets().get(0).verdict()).isEqualTo(HarnessRolloutVerdict.UNKNOWN);
		assertThat(VALIDATOR.validate(newer)).isEmpty();
	}

	@Test
	void outcomesRefuseImpossibleStatesAndNullElements() {
		HarnessCommitSha sha = new HarnessCommitSha("c".repeat(40));
		HarnessSetName audit = new HarnessSetName("audit");
		HarnessPlanDigest digest = new HarnessPlanDigest("1".repeat(64));
		HarnessChangeSummary none = new HarnessChangeSummary(0, 0, 0);
		HarnessPackageFinding finding = new HarnessPackageFinding(HarnessPackageFindingCode.PACKAGE_YAML_MISSING, "m", List.of());
		assertThat(VALIDATOR.validate(new HarnessPackageCheckOutcome(HarnessPackageCheckState.PASSED, List.of(finding)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPackageCheckOutcome(HarnessPackageCheckState.FAILED, List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPackageFinding(HarnessPackageFindingCode.PACKAGE_YAML_INVALID, "m", List.of("a", "b")))).isNotEmpty();

		HarnessRolloutSetVerdict passed = new HarnessRolloutSetVerdict(audit, HarnessRolloutVerdict.PASSED, List.of(digest), List.of(none), List.of());
		HarnessRolloutSetVerdict refused = new HarnessRolloutSetVerdict(audit, HarnessRolloutVerdict.REFUSED, List.of(), List.of(), List.of(WHY));
		assertThat(VALIDATOR.validate(passed)).isEmpty();
		assertThat(VALIDATOR.validate(refused)).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutSetVerdict(audit, HarnessRolloutVerdict.PASSED, List.of(), List.of(none), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutSetVerdict(audit, HarnessRolloutVerdict.REFUSED, List.of(digest), List.of(), List.of(WHY)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutSetVerdict(audit, HarnessRolloutVerdict.REFUSED, List.of(), List.of(), List.of()))).isNotEmpty();

		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.PASSED, List.of(), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.PASSED, List.of(), List.of(refused)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.PASSED, List.of(WHY), List.of(passed)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.PASSED, List.of(), List.of(passed)))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.REFUSED, List.of(), List.of(passed)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.REFUSED, List.of(), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("not-a-tenant", HarnessRolloutTestState.REFUSED, List.of(WHY), List.of()))).isNotEmpty();

		HarnessRolloutSetApply applied = new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.APPLIED, List.of(sha), List.of());
		HarnessRolloutSetApply stale = new HarnessRolloutSetApply(new HarnessSetName("reports"), HarnessRolloutApplyVerdict.STALE, List.of(), List.of());
		HarnessRolloutSetApply notApplied = new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.REFUSED, List.of(), List.of(WHY));
		assertThat(VALIDATOR.validate(applied)).isEmpty();
		assertThat(VALIDATOR.validate(stale)).isEmpty();
		assertThat(VALIDATOR.validate(notApplied)).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.APPLIED, List.of(), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.STALE, List.of(sha), List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.REFUSED, List.of(), List.of()))).isNotEmpty();

		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.APPLIED, List.of(), List.of(applied)))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.APPLIED, List.of(), List.of(applied, stale)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.INCOMPLETE, List.of(), List.of(applied, stale)))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.INCOMPLETE, List.of(), List.of(applied)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.REFUSED, List.of(), List.of(stale)))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.REFUSED, List.of(), List.of(applied)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.REFUSED, List.of(WHY), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.REFUSED, List.of(), List.of()))).isNotEmpty();

		HarnessConsumerSet set = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_CONSUMERS.json(),
			HarnessPackageConsumers.class).tenants().get(0).sets().get(0);
		assertThat(VALIDATOR.validate(new HarnessConsumerSet(audit, set.requirement(), List.of(), sha,
			List.of(new HarnessPackageVersion("1.0.0"), new HarnessPackageVersion("1.0.1")), HarnessTaken.DIRECT, sha,
			"2026-12-01T09:30:00Z"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessConsumerSet(audit, set.requirement(), List.of(), sha, List.of(),
			HarnessTaken.DIRECT, sha, "yesterday"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessUnreadableConsumer("U1", List.of(audit, audit), HarnessUnreadableReason.UNKNOWN, "m"))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessUnreadableConsumer("U1", List.of(), HarnessUnreadableReason.TENANT_UNREADABLE, "m"))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessConsumerTenant("U1", List.of()))).isNotEmpty();
		assertThatThrownBy(() -> new HarnessRolloutRequest(new HarnessActingUser(222_222L, 1L), new HarnessPackageName("a"),
			sha, java.util.Arrays.asList((HarnessPackageTagAt) null), List.of(), new HarnessRolloutId("r"))).isInstanceOf(NullPointerException.class);
	}

	@Test
	void aNestedVerdictOnlyNewerThanThisReaderStillValidates() {
		HarnessRolloutTestOutcome test = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_TEST_NEWER_VERDICT.json(),
			HarnessRolloutTestOutcome.class);
		assertThat(test.state()).isEqualTo(HarnessRolloutTestState.PASSED);
		assertThat(test.sets().get(1).verdict()).isEqualTo(HarnessRolloutVerdict.UNKNOWN);
		assertThat(VALIDATOR.validate(test)).isEmpty();
		HarnessRolloutApplyOutcome apply = MAPPER.readValue(HarnessWireSamples.PACKAGE_ROLLOUT_APPLY_NEWER_VERDICT.json(),
			HarnessRolloutApplyOutcome.class);
		assertThat(apply.state()).isEqualTo(HarnessRolloutApplyState.APPLIED);
		assertThat(apply.sets().get(1).verdict()).isEqualTo(HarnessRolloutApplyVerdict.UNKNOWN);
		assertThat(VALIDATOR.validate(apply)).isEmpty();
	}

	@Test
	void aSetHasOneEntryAndATagOneCommit() {
		HarnessCommitSha shaA = new HarnessCommitSha("a".repeat(40));
		HarnessCommitSha shaB = new HarnessCommitSha("b".repeat(40));
		HarnessSetName audit = new HarnessSetName("audit");
		HarnessRolloutSetApply applied = new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.APPLIED, List.of(shaA), List.of());
		HarnessRolloutSetApply appliedElsewhere = new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.APPLIED, List.of(shaB), List.of());
		HarnessRolloutSetApply stale = new HarnessRolloutSetApply(audit, HarnessRolloutApplyVerdict.STALE, List.of(), List.of());
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.APPLIED, List.of(), List.of(applied, appliedElsewhere)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutApplyOutcome("U1", HarnessRolloutApplyState.INCOMPLETE, List.of(), List.of(applied, stale)))).isNotEmpty();
		HarnessRolloutSetVerdict passed = new HarnessRolloutSetVerdict(audit, HarnessRolloutVerdict.PASSED,
			List.of(new HarnessPlanDigest("1".repeat(64))), List.of(new HarnessChangeSummary(0, 0, 0)), List.of());
		assertThat(VALIDATOR.validate(new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.PASSED, List.of(), List.of(passed, passed)))).isNotEmpty();
		HarnessPackageTagAt tagA = new HarnessPackageTagAt(new HarnessPackageTag("v1.0.0"), shaA);
		HarnessPackageTagAt tagB = new HarnessPackageTagAt(new HarnessPackageTag("v1.0.0"), shaB);
		HarnessPackageTagAt other = new HarnessPackageTagAt(new HarnessPackageTag("v1.0.1"), shaB);
		HarnessPackageName name = new HarnessPackageName("a");
		assertThat(VALIDATOR.validate(new HarnessPackageCheckRequest(name, shaA, List.of(tagA, tagB)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessPackageCheckRequest(name, shaA, List.of(tagA, other)))).isEmpty();
		HarnessActingUser user = new HarnessActingUser(222_222L, 1L);
		HarnessRolloutId id = new HarnessRolloutId("r");
		assertThat(VALIDATOR.validate(new HarnessRolloutRequest(user, name, shaA, List.of(tagA, tagB), List.of(), id))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessRolloutRequest(user, name, shaA, List.of(tagA, other), List.of(), id))).isEmpty();
	}

	@Test
	void numericPrereleaseIdentifiersHaveNoLeadingZeroes() {
		for (String bad : List.of("1.0.0-01", "1.0.0-rc.01", "1.0.0-0.00")) {
			assertThatThrownBy(() -> new HarnessPackageVersion(bad)).as(bad).isInstanceOf(IllegalArgumentException.class);
			assertThatThrownBy(() -> new HarnessPackageTag("v" + bad)).as(bad).isInstanceOf(IllegalArgumentException.class);
		}
		for (String good : List.of("1.0.0-0", "1.0.0-rc.1", "1.0.0-0a", "1.0.0-alpha-1.10", "1.0.0-x.0.7+001")) {
			assertThat(new HarnessPackageVersion(good).value()).isEqualTo(good);
			assertThat(new HarnessPackageTag("v" + good).version().value()).isEqualTo(good);
		}
	}

	@Test
	void anAnswerCopiesItsListsDefensively() {
		ArrayList<HarnessRolloutRefusal> refusals = new ArrayList<>(List.of(WHY));
		HarnessRolloutTestOutcome outcome = new HarnessRolloutTestOutcome("U1", HarnessRolloutTestState.REFUSED, refusals, List.of());
		refusals.clear();
		assertThat(outcome.refusals()).hasSize(1);
		assertThatThrownBy(() -> outcome.refusals().clear()).isInstanceOf(UnsupportedOperationException.class);
	}

	@Test
	void thePathsAreSpelledOnce() {
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.PACKAGE_CHECK).isEqualTo("/harness/package-check");
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.PACKAGE_CONSUMERS).isEqualTo("/harness/package-consumers");
		assertThat(HarnessPaths.PACKAGE_PARAM).isEqualTo("package");
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.PACKAGE_ROLLOUT + "/U1/" + HarnessPaths.ROLLOUT_TEST)
			.isEqualTo("/harness/package-rollout/U1/test");
		assertThat(HarnessPaths.ROLLOUT_APPLY).isEqualTo("apply");
	}
}
