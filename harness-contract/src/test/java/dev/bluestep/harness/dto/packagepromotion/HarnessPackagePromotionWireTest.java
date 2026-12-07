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
		new Sample(HarnessWireSamples.PACKAGE_PROMOTION_STATUS_NOT_STARTED, HarnessPromotionStatus.class));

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
		assertThat(finish.repoName().value()).isEqualTo("b6p-FID-EXAMPLE-1");
	}

	@Test
	void aMalformedIdentifierIsRefused() {
		assertThatThrownBy(() -> new HarnessCommitSha("abc")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessCommitSha("A".repeat(40))).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessRepoName("marketplace-x")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessRepoName("b6p-")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new HarnessAltId(" ")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> MAPPER.readValue("{\"commit\":\"zz\"}", HarnessCommitRequest.class)).isNotNull();
	}

	@Test
	void anActingUserMustBeAKeyWithAPositiveSeqnum() {
		assertThat(VALIDATOR.validate(new HarnessActingUser(222_222L, 0L))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessActingUser(222_222L, 7L))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessPrepareOutcome("u1", HarnessPromotionPrepareState.READY, List.of(), "",
			List.of(), List.of()))).isNotEmpty();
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
}
