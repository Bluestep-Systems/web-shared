package dev.bluestep.harness.dto.tenantrelay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.repositories.HarnessRepositoryActor;
import dev.bluestep.harness.dto.repositories.HarnessRepositoryActorRole;
import dev.bluestep.harness.dto.tenantprovisioning.HarnessResellerKey;
import dev.bluestep.harness.relay.HarnessRelayRegistry;
import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The tenant relay wire under Jackson 3: every sample binds to its record, writes exactly the sample back and
 * validates; a newer web's values bind as UNKNOWN; outcome and content agree; refusals carry a version or a message
 * only where they may; the untyped JSON is JSON, capped and measured as Jackson writes it; and the request samples name
 * the documents this artifact ships.
 */
@SuppressWarnings("removal") // the 1.11.0 relay, deprecated by 1.12.0, is still on the wire until Console stops calling it
class HarnessTenantRelayWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static final String T1 = "U9000000000001";

	static final HarnessRepositoryActor SUPER = HarnessRepositoryActor.superUser(new HarnessActingUser(222_222L, 31L));

	static final String REQUEST_ID = "5b0c6a1e-2f4d-4c8a-9e1b-7d3f0a6c2b19";

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.TENANT_RELAY_REQUEST_CAPABILITIES, HarnessTenantRelayRequest.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_REQUEST_CHANGE_HISTORY, HarnessTenantRelayRequest.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_ANSWERED_CAPABILITIES, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_ANSWERED_CHANGE_HISTORY, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_ANSWERED_PARTIAL, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_REFUSED_NOT_FOUND, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_REFUSED_ADDRESS, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_REFUSED_STALE, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_REFUSED_PRECONDITION, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_NOT_SEATED, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_DOCUMENT_UNKNOWN, HarnessTenantRelayAnswer.class),
		new Sample(HarnessWireSamples.TENANT_RELAY_TENANT_ABSENT, HarnessTenantRelayAnswer.class));

	static JsonNode tree(String json) {
		return MAPPER.readTree(json);
	}

	static List<String> violations(Object value) {
		return VALIDATOR.validate(value).stream().map(ConstraintViolation::getPropertyPath).map(Object::toString)
			.sorted().toList();
	}

	static HarnessTenantRelayRequest request(Map<String, ?> variables, String clientAddress) {
		return new HarnessTenantRelayRequest(SUPER,
			HarnessRelayRegistry.shipped().byId("capabilities").orElseThrow().ref(), cast(variables), clientAddress,
			REQUEST_ID);
	}

	@SuppressWarnings("unchecked")
	static Map<String, Object> cast(Map<String, ?> map) {
		return (Map<String, Object>) map;
	}

	@Test
	void everySampleBindsRoundTripsAndValidates() {
		for (Sample sample : SAMPLES) {
			Object bound = MAPPER.readValue(sample.wire().json(), sample.type());
			assertThat(tree(MAPPER.writeValueAsString(bound))).as(sample.wire().name())
				.isEqualTo(tree(sample.wire().json()));
			assertThat(violations(bound)).as(sample.wire().name()).isEmpty();
		}
	}

	@Test
	void everyTenantRelaySampleIsUnderTest() {
		List<HarnessWireSamples> covered = SAMPLES.stream().map(Sample::wire).toList();
		assertThat(List.of(HarnessWireSamples.values())).filteredOn(s -> s.name().startsWith("TENANT_RELAY_"))
			.filteredOn(s -> s != HarnessWireSamples.TENANT_RELAY_NEWER_OUTCOME).allMatch(covered::contains);
	}

	@Test
	void theRequestSamplesNameTheShippedDocuments() {
		for (HarnessWireSamples wire : List.of(HarnessWireSamples.TENANT_RELAY_REQUEST_CAPABILITIES,
				HarnessWireSamples.TENANT_RELAY_REQUEST_CHANGE_HISTORY)) {
			HarnessTenantRelayRequest bound = MAPPER.readValue(wire.json(), HarnessTenantRelayRequest.class);
			assertThat(HarnessRelayRegistry.shipped().resolve(bound.document())).as(wire.name()).isPresent();
		}
	}

	@Test
	void theSamplesSayWhatTheyClaim() {
		HarnessTenantRelayRequest history = MAPPER.readValue(
			HarnessWireSamples.TENANT_RELAY_REQUEST_CHANGE_HISTORY.json(), HarnessTenantRelayRequest.class);
		assertThat(history.actor().role()).isEqualTo(HarnessRepositoryActorRole.RESELLER);
		assertThat(history.actor().reseller()).containsExactly(new HarnessResellerKey(111_222L, 7831L));
		assertThat(history.variables()).containsEntry("first", 25).containsKey("after");
		assertThat(history.variables().get("after")).as("an explicit GraphQL null survives").isNull();
		assertThat(history.clientAddress()).isEqualTo("2001:db8::7");
		HarnessTenantRelayAnswer partial = MAPPER.readValue(HarnessWireSamples.TENANT_RELAY_ANSWERED_PARTIAL.json(),
			HarnessTenantRelayAnswer.class);
		assertThat(partial.outcome()).isEqualTo(HarnessRelayOutcome.ANSWERED);
		assertThat(partial.refusals()).singleElement().satisfies(refusal -> {
			assertThat(refusal.code()).isEqualTo(HarnessRelayRefusalCode.FORBIDDEN);
			assertThat(refusal.path()).containsExactly("history", "edges", "0", "node", "modifier");
		});
		HarnessTenantRelayAnswer stale = MAPPER.readValue(HarnessWireSamples.TENANT_RELAY_REFUSED_STALE.json(),
			HarnessTenantRelayAnswer.class);
		assertThat(stale.refusals().getFirst().currentVersion()).containsExactly(8);
		HarnessTenantRelayAnswer address = MAPPER.readValue(HarnessWireSamples.TENANT_RELAY_REFUSED_ADDRESS.json(),
			HarnessTenantRelayAnswer.class);
		assertThat(address.refusals().getFirst().reason()).containsExactly("ADDRESS_NOT_ALLOWED");
	}

	@Test
	void aNewerWebsValuesBindAsUnknown() {
		HarnessTenantRelayAnswer newer = MAPPER.readValue(HarnessWireSamples.TENANT_RELAY_NEWER_OUTCOME.json(),
			HarnessTenantRelayAnswer.class);
		assertThat(newer.outcome()).isEqualTo(HarnessRelayOutcome.UNKNOWN);
		assertThat(newer.refusals().getFirst().code()).isEqualTo(HarnessRelayRefusalCode.UNKNOWN);
		assertThat(violations(newer)).isEmpty();
	}

	@Test
	void outcomeAndContentAgree() {
		Map<String, Object> data = Map.of("adminScope", Map.of("organizationAdmin", true));
		HarnessRelayRefusal notFound = HarnessRelayRefusal.of(HarnessRelayRefusalCode.NOT_FOUND);
		assertThat(violations(HarnessTenantRelayAnswer.answered(T1, data, List.of()))).isEmpty();
		assertThat(violations(HarnessTenantRelayAnswer.answered(T1, data, List.of(notFound)))).isEmpty();
		assertThat(violations(HarnessTenantRelayAnswer.refused(T1, List.of(notFound)))).isEmpty();
		assertThat(violations(HarnessTenantRelayAnswer.bare(T1, HarnessRelayOutcome.NOT_SEATED))).isEmpty();
		assertThat(violations(HarnessTenantRelayAnswer.refused(T1, List.of())))
			.containsExactly("contentConsistentWithOutcome");
		assertThat(violations(new HarnessTenantRelayAnswer(T1, HarnessRelayOutcome.ANSWERED, List.of(), List.of())))
			.containsExactly("contentConsistentWithOutcome");
		assertThat(violations(new HarnessTenantRelayAnswer(T1, HarnessRelayOutcome.REFUSED, List.of(data),
			List.of(notFound)))).containsExactly("contentConsistentWithOutcome");
		assertThat(violations(new HarnessTenantRelayAnswer(T1, HarnessRelayOutcome.TENANT_ABSENT, List.of(),
			List.of(notFound)))).containsExactly("contentConsistentWithOutcome");
		assertThat(violations(new HarnessTenantRelayAnswer("U01", HarnessRelayOutcome.NOT_SEATED, List.of(),
			List.of()))).containsExactly("tenant");
	}

	@Test
	void refusalsCarryAVersionOrAMessageOnlyWhereTheyMay() {
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.CONCURRENT_MODIFICATION, List.of(),
			List.of("updateRelateForm"), List.of(8), List.of()))).isEmpty();
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.NOT_FOUND, List.of(), List.of(),
			List.of(8), List.of()))).containsExactly("consistentWithCode");
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.PRECONDITION, List.of(), List.of(),
			List.of(), List.of("Summary: at most 500 characters")))).isEmpty();
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.INTERNAL, List.of(), List.of(),
			List.of(), List.of("java.lang.NullPointerException at ...")))).containsExactly("consistentWithCode");
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.FORBIDDEN, List.of(), List.of(),
			List.of(), List.of("no")))).containsExactly("consistentWithCode");
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.PRECONDITION, List.of(), List.of(),
			List.of(), List.of("two\nlines")))).containsExactly("message[0].<list element>");
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.FORBIDDEN, List.of("not-permitted"),
			List.of(), List.of(), List.of()))).containsExactly("reason[0].<list element>");
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.FORBIDDEN,
			List.of(HarnessRelayRefusal.REASON_NOT_IN_TIERS), List.of("history", "edges", "0", "node"), List.of(),
			List.of()))).isEmpty();
		assertThat(violations(new HarnessRelayRefusal(HarnessRelayRefusalCode.NOT_FOUND, List.of(), List.of("01"),
			List.of(), List.of()))).containsExactly("path[0].<list element>");
	}

	@Test
	void theClientAddressIsAnIpLiteral() {
		for (String address : List.of("203.0.113.7", "0.0.0.0", "255.255.255.255", "2001:db8::7", "::1",
				"::ffff:203.0.113.7")) {
			assertThat(violations(request(Map.of(), address))).as(address).isEmpty();
		}
		for (String address : List.of("example.com", "cafe.be", "256.1.1.1", "1.2.3", "01.2.3.4", "fe80::1%eth0",
				"", "203.0.113.7 ", "localhost")) {
			assertThat(violations(request(Map.of(), address))).as(address).containsExactly("clientAddress");
		}
	}

	@Test
	void theVariablesAreJsonUnderTheirCap() {
		Map<String, Object> nulls = new HashMap<>();
		nulls.put("after", null);
		assertThat(violations(request(nulls, "203.0.113.7"))).isEmpty();
		assertThat(violations(request(Map.of("$id", "x"), "203.0.113.7"))).containsExactly("variables<K>[$id].<map key>");
		int overhead = "{\"v\":\"\"}".length();
		String fits = "x".repeat(HarnessTenantRelayRequest.MAX_VARIABLES_BYTES - overhead);
		assertThat(violations(request(Map.of("v", fits), "203.0.113.7"))).isEmpty();
		assertThat(violations(request(Map.of("v", fits + "x"), "203.0.113.7")))
			.containsExactly("variablesWithinCap");
		assertThatThrownBy(() -> request(Map.of("at", Instant.EPOCH), "203.0.113.7"))
			.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("not a JSON value");
		assertThatThrownBy(() -> request(Map.of("n", Double.NaN), "203.0.113.7"))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> request(Map.of("m", Map.of(1, "one")), "203.0.113.7"))
			.isInstanceOf(IllegalArgumentException.class).hasMessageContaining("key is a string");
		Map<String, Object> deep = new HashMap<>();
		Map<String, Object> cursor = deep;
		for (int i = 0; i < HarnessRelayJson.MAX_DEPTH; i++) {
			Map<String, Object> next = new HashMap<>();
			cursor.put("d", next);
			cursor = next;
		}
		assertThatThrownBy(() -> request(deep, "203.0.113.7")).isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("deeper");
	}

	@Test
	void theVariablesCannotChangeOnceBuilt() {
		List<Object> ids = new ArrayList<>(List.of("a"));
		Map<String, Object> variables = new LinkedHashMap<>();
		variables.put("ids", ids);
		HarnessTenantRelayRequest built = request(variables, "203.0.113.7");
		ids.add("b");
		variables.put("more", 1);
		assertThat(built.variables()).containsOnlyKeys("ids");
		assertThat(built.variables().get("ids")).isEqualTo(List.of("a"));
		assertThatThrownBy(() -> built.variables().put("x", 1)).isInstanceOf(UnsupportedOperationException.class);
	}

	@Test
	void theDataIsCapped() {
		int overhead = "{\"v\":\"\"}".length();
		String fits = "x".repeat(HarnessTenantRelayAnswer.MAX_DATA_BYTES - overhead);
		assertThat(violations(HarnessTenantRelayAnswer.answered(T1, Map.of("v", fits), List.of()))).isEmpty();
		assertThat(violations(HarnessTenantRelayAnswer.answered(T1, Map.of("v", fits + "x"), List.of())))
			.containsExactly("dataWithinCap");
	}

	@Test
	void theSizeIsWhatJacksonWrites() {
		Map<String, Object> value = new LinkedHashMap<>();
		value.put("plain", "Intake form");
		value.put("escapes", "a \"quoted\" back\\slash\n\ttab\r\b\f and \u0001 control");
		value.put("unicode", "caf\u00e9 \u4e2d\u6587 \ud83d\ude00");
		value.put("unpaired", "\ud800 high alone, low alone \udc00, reversed \udc00\ud800, at the end \ud83d");
		value.put("numbers", List.of(0, -12, 3_000_000_000L, 1.5, new BigDecimal("12.50")));
		value.put("flags", List.of(true, false));
		value.put("nothing", null);
		value.put("nested", Map.of("empty", List.of(), "object", Map.of()));
		Map<String, Object> copy = HarnessRelayJson.copyObject(value);
		assertThat(HarnessRelayJson.encodedSize(copy, Long.MAX_VALUE))
			.isEqualTo(MAPPER.writeValueAsBytes(copy).length);
		for (HarnessWireSamples wire : List.of(HarnessWireSamples.TENANT_RELAY_ANSWERED_CHANGE_HISTORY,
				HarnessWireSamples.TENANT_RELAY_ANSWERED_CAPABILITIES)) {
			Map<String, Object> data = MAPPER.readValue(wire.json(), HarnessTenantRelayAnswer.class).data().getFirst();
			assertThat(HarnessRelayJson.encodedSize(data, Long.MAX_VALUE)).as(wire.name())
				.isEqualTo(MAPPER.writeValueAsBytes(data).length);
		}
		assertThat(HarnessRelayJson.encodedSize(copy, 10)).as("counting stops past the limit").isGreaterThan(10);
	}

	@Test
	void unpairedSurrogatesCannotSlipUnderTheCap() {
		String lone = "\ud800".repeat(11_000);
		HarnessTenantRelayRequest built = request(Map.of("v", lone), "203.0.113.7");
		assertThat(MAPPER.writeValueAsBytes(built.variables()).length)
			.isGreaterThan(HarnessTenantRelayRequest.MAX_VARIABLES_BYTES);
		assertThat(violations(built)).containsExactly("variablesWithinCap");
	}

	@Test
	void toStringCarriesNoValuesOrData() {
		HarnessTenantRelayRequest request = MAPPER.readValue(
			HarnessWireSamples.TENANT_RELAY_REQUEST_CHANGE_HISTORY.json(), HarnessTenantRelayRequest.class);
		assertThat(request.toString()).isEqualTo("HarnessTenantRelayRequest[document=change-history, variables=3, "
			+ "requestId=0e9d8c7b-6a5f-4e3d-8c2b-1a0f9e8d7c6b]").doesNotContain("200105___12", "2001:db8::7", "4242");
		HarnessTenantRelayAnswer answer = MAPPER.readValue(
			HarnessWireSamples.TENANT_RELAY_ANSWERED_CHANGE_HISTORY.json(), HarnessTenantRelayAnswer.class);
		assertThat(answer.toString()).isEqualTo("HarnessTenantRelayAnswer[outcome=ANSWERED, data=1, refusals=0]")
			.doesNotContain("Intake", "Dana Reyes");
		HarnessTenantRelayAnswer refused = MAPPER.readValue(
			HarnessWireSamples.TENANT_RELAY_REFUSED_PRECONDITION.json(), HarnessTenantRelayAnswer.class);
		assertThat(refused.toString()).isEqualTo("HarnessTenantRelayAnswer[outcome=REFUSED, data=0, refusals=1]");
	}

	@Test
	void thePathIsWhereWebAndWebGlobalExpectIt() {
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.TENANT_RELAY).isEqualTo("/harness/tenant-relay");
	}
}
