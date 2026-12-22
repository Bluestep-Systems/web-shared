package dev.bluestep.harness.dto.tenantrelay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The tenant GraphQL wire (1.12.0) under Jackson 3: every sample binds, writes exactly the sample back and validates; an
 * origin or an operation type web does not know fails the binding (a {@code 400}, nothing run); the document and the
 * variables are capped and the operation name is one GraphQL name at most; a request never prints its text or values;
 * DOCUMENT_INVALID carries nothing; and the path is where web and web-global expect it.
 */
class HarnessTenantGraphQlWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static final HarnessRepositoryActor SUPER = HarnessRepositoryActor.superUser(new HarnessActingUser(222_222L, 31L));

	static final String REQUEST_ID = "5b0c6a1e-2f4d-4c8a-9e1b-7d3f0a6c2b19";

	static final String QUERY = "query Capabilities { adminScope { organizationAdmin } }";

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.TENANT_GRAPHQL_REQUEST_QUERY, HarnessTenantGraphQlRequest.class),
		new Sample(HarnessWireSamples.TENANT_GRAPHQL_REQUEST_MUTATION, HarnessTenantGraphQlRequest.class),
		new Sample(HarnessWireSamples.TENANT_GRAPHQL_DOCUMENT_INVALID, HarnessTenantRelayAnswer.class));

	static JsonNode tree(String json) {
		return MAPPER.readTree(json);
	}

	static List<String> violations(Object value) {
		return VALIDATOR.validate(value).stream().map(ConstraintViolation::getPropertyPath).map(Object::toString)
			.sorted().toList();
	}

	static HarnessTenantGraphQlRequest request(String query, List<String> operationName, Map<String, ?> variables) {
		return new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE, HarnessGraphQlOperationType.QUERY, query,
			operationName, List.of(), cast(variables), "203.0.113.7", REQUEST_ID);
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
	void everyTenantGraphQlSampleIsUnderTest() {
		List<HarnessWireSamples> covered = SAMPLES.stream().map(Sample::wire).toList();
		assertThat(List.of(HarnessWireSamples.values())).filteredOn(s -> s.name().startsWith("TENANT_GRAPHQL_"))
			.allMatch(covered::contains);
	}

	@Test
	void theSamplesSayWhatTheyClaim() {
		HarnessTenantGraphQlRequest query = MAPPER.readValue(HarnessWireSamples.TENANT_GRAPHQL_REQUEST_QUERY.json(),
			HarnessTenantGraphQlRequest.class);
		assertThat(query.origin()).isEqualTo(HarnessCallOrigin.CONSOLE);
		assertThat(query.operationType()).isEqualTo(HarnessGraphQlOperationType.QUERY);
		assertThat(query.operationName()).containsExactly("TenantCapabilities");
		assertThat(query.query()).startsWith("query TenantCapabilities {");
		assertThat(query.variables()).isEmpty();
		HarnessTenantGraphQlRequest mutation = MAPPER.readValue(
			HarnessWireSamples.TENANT_GRAPHQL_REQUEST_MUTATION.json(), HarnessTenantGraphQlRequest.class);
		assertThat(mutation.actor().role()).isEqualTo(HarnessRepositoryActorRole.RESELLER);
		assertThat(mutation.actor().reseller()).containsExactly(new HarnessResellerKey(111_222L, 7831L));
		assertThat(mutation.operationType()).isEqualTo(HarnessGraphQlOperationType.MUTATION);
		assertThat(mutation.operationName()).as("one operation, named by nobody").isEmpty();
		assertThat(mutation.mutationField()).containsExactly("updateScriptFormula");
		assertThat(query.mutationField()).isEmpty();
		assertThat(mutation.query()).startsWith("fragment FormulaSettings").contains("mutation DisableFormula(");
		assertThat(mutation.variables()).containsEntry("expectedVersion", 7);
		assertThat(mutation.clientAddress()).isEqualTo("2001:db8::7");
		HarnessTenantRelayAnswer invalid = MAPPER.readValue(HarnessWireSamples.TENANT_GRAPHQL_DOCUMENT_INVALID.json(),
			HarnessTenantRelayAnswer.class);
		assertThat(invalid.outcome()).isEqualTo(HarnessRelayOutcome.DOCUMENT_INVALID);
	}

	@Test
	void anOriginOrOperationTypeWebDoesNotKnowFailsTheBinding() {
		String json = HarnessWireSamples.TENANT_GRAPHQL_REQUEST_QUERY.json();
		assertThatThrownBy(() -> MAPPER.readValue(json.replace("\"CONSOLE\"", "\"BROWSER\""),
			HarnessTenantGraphQlRequest.class)).isInstanceOf(JacksonException.class);
		assertThatThrownBy(() -> MAPPER.readValue(json.replace("\"QUERY\"", "\"SUBSCRIPTION\""),
			HarnessTenantGraphQlRequest.class)).isInstanceOf(JacksonException.class);
		// Only the exact name binds: never an ordinal, as a number or as text, nor another case.
		for (String wrong : List.of("0", "\"0\"", "\"console\"", "null")) {
			assertThatThrownBy(() -> MAPPER.readValue(json.replace("\"CONSOLE\"", wrong),
				HarnessTenantGraphQlRequest.class)).as("origin " + wrong).isInstanceOf(JacksonException.class);
		}
		for (String wrong : List.of("0", "1", "\"1\"", "\"query\"", "null")) {
			assertThatThrownBy(() -> MAPPER.readValue(json.replace("\"QUERY\"", wrong),
				HarnessTenantGraphQlRequest.class)).as("operationType " + wrong).isInstanceOf(JacksonException.class);
		}
	}

	@Test
	void aMutationNamesItsOneFieldAndAQueryNone() {
		assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
			HarnessGraphQlOperationType.MUTATION, "mutation M { a }", List.of(), List.of("a"), Map.of(), "203.0.113.7",
			REQUEST_ID))).isEmpty();
		assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
			HarnessGraphQlOperationType.MUTATION, "mutation M { a }", List.of(), List.of(), Map.of(), "203.0.113.7",
			REQUEST_ID))).containsExactly("mutationFieldConsistent");
		assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
			HarnessGraphQlOperationType.QUERY, QUERY, List.of(), List.of("adminScope"), Map.of(), "203.0.113.7",
			REQUEST_ID))).containsExactly("mutationFieldConsistent");
		assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
			HarnessGraphQlOperationType.MUTATION, "mutation M { a }", List.of(), List.of("a", "b"), Map.of(),
			"203.0.113.7", REQUEST_ID))).containsExactlyInAnyOrder("mutationField", "mutationFieldConsistent");
		assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
			HarnessGraphQlOperationType.MUTATION, "mutation M { a }", List.of(), List.of("not a name"), Map.of(),
			"203.0.113.7", REQUEST_ID))).containsExactly("mutationField[0].<list element>");
	}

	@Test
	void aPropertyThisVersionDoesNotKnowFailsTheBinding() {
		final tools.jackson.databind.node.ObjectNode request = (tools.jackson.databind.node.ObjectNode) tree(
			HarnessWireSamples.TENANT_GRAPHQL_REQUEST_QUERY.json());
		request.put("stepUp", "SPEND");
		assertThatThrownBy(() -> MAPPER.readValue(request.toString(), HarnessTenantGraphQlRequest.class))
			.isInstanceOf(JacksonException.class);
		// Absent, not only null: origin, operationType and mutationField are each required.
		for (final String member : List.of("origin", "operationType", "mutationField")) {
			final tools.jackson.databind.node.ObjectNode without = (tools.jackson.databind.node.ObjectNode) tree(
				HarnessWireSamples.TENANT_GRAPHQL_REQUEST_QUERY.json());
			without.remove(member);
			assertThatThrownBy(() -> MAPPER.readValue(without.toString(), HarnessTenantGraphQlRequest.class)).as(member)
				.isInstanceOf(JacksonException.class);
		}
		// An answer, which a newer web may extend, still ignores what it does not know.
		final tools.jackson.databind.node.ObjectNode answer = (tools.jackson.databind.node.ObjectNode) tree(
			HarnessWireSamples.TENANT_GRAPHQL_DOCUMENT_INVALID.json());
		answer.put("somethingNewer", 1);
		assertThat(MAPPER.readValue(answer.toString(), HarnessTenantRelayAnswer.class).outcome())
			.isEqualTo(HarnessRelayOutcome.DOCUMENT_INVALID);
	}

	@Test
	void theDocumentIsThereAndCapped() {
		assertThat(violations(request(QUERY, List.of(), Map.of()))).isEmpty();
		assertThat(violations(request("", List.of(), Map.of()))).containsExactly("queryWithinCap");
		assertThat(violations(request(" \n\t", List.of(), Map.of()))).containsExactly("queryWithinCap");
		String atCap = "query Q { a }" + " ".repeat(HarnessTenantGraphQlRequest.MAX_QUERY_BYTES - 13);
		assertThat(violations(request(atCap, List.of(), Map.of()))).isEmpty();
		assertThat(violations(request(atCap + " ", List.of(), Map.of()))).containsExactly("queryWithinCap");
		// Measured in UTF-8 bytes: each é is two.
		String wide = "query Q { a } #" + "é".repeat(HarnessTenantGraphQlRequest.MAX_QUERY_BYTES / 2);
		assertThat(violations(request(wide, List.of(), Map.of()))).containsExactly("queryWithinCap");
	}

	@Test
	void theOperationNameIsOneGraphQlNameAtMost() {
		assertThat(violations(request(QUERY, List.of("Capabilities"), Map.of()))).isEmpty();
		assertThat(violations(request(QUERY, List.of("_a1"), Map.of()))).isEmpty();
		assertThat(violations(request(QUERY, List.of("A", "B"), Map.of()))).containsExactly("operationName");
		assertThat(violations(request(QUERY, List.of("1a"), Map.of()))).containsExactly("operationName[0].<list element>");
		assertThat(violations(request(QUERY, List.of("a-b"), Map.of()))).containsExactly("operationName[0].<list element>");
		assertThat(violations(request(QUERY, List.of("a".repeat(129)), Map.of())))
			.containsExactly("operationName[0].<list element>");
	}

	@Test
	void theVariablesAreJsonUnderTheirCap() {
		Map<String, Object> variables = new LinkedHashMap<>();
		variables.put("id", "200105___12");
		variables.put("after", null);
		assertThat(violations(request(QUERY, List.of(), variables))).isEmpty();
		assertThat(violations(request(QUERY, List.of(), Map.of("$id", 1)))).hasSize(1);
		assertThat(violations(request(QUERY, List.of(),
			Map.of("big", "x".repeat(HarnessTenantGraphQlRequest.MAX_VARIABLES_BYTES))))).containsExactly("variablesWithinCap");
		assertThatThrownBy(() -> request(QUERY, List.of(), Map.of("when", new Object())))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void theRequestCannotChangeOnceBuilt() {
		List<String> names = new java.util.ArrayList<>(List.of("Capabilities"));
		Map<String, Object> variables = new LinkedHashMap<>(Map.of("id", "1"));
		HarnessTenantGraphQlRequest request = request(QUERY, names, variables);
		names.add("Other");
		variables.put("id", "2");
		assertThat(request.operationName()).containsExactly("Capabilities");
		assertThat(request.variables()).containsEntry("id", "1");
	}

	@Test
	void theClientAddressIsAnIpLiteral() {
		for (String address : List.of("203.0.113.7", "2001:db8::7", "::1")) {
			assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
				HarnessGraphQlOperationType.QUERY, QUERY, List.of(), List.of(), Map.of(), address, REQUEST_ID))).as(address).isEmpty();
		}
		for (String address : List.of("example.com", "203.0.113.256", "fe80::1%eth0", "")) {
			assertThat(violations(new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
				HarnessGraphQlOperationType.QUERY, QUERY, List.of(), List.of(), Map.of(), address, REQUEST_ID))).as(address)
				.containsExactly("clientAddress");
		}
	}

	@Test
	void toStringCarriesNoTextOrValues() {
		HarnessTenantGraphQlRequest request = MAPPER.readValue(
			HarnessWireSamples.TENANT_GRAPHQL_REQUEST_MUTATION.json(), HarnessTenantGraphQlRequest.class);
		assertThat(request.toString())
			.isEqualTo("HarnessTenantGraphQlRequest[origin=CONSOLE, MUTATION (unnamed) field updateScriptFormula, "
				+ "variables=2, requestId=0e9d8c7b-6a5f-4e3d-8c2b-1a0f9e8d7c6b]")
			.doesNotContain("expectedVersion", "200105___12", "2001:db8", "4242");
		assertThat(request(QUERY, List.of("Capabilities"), Map.of()).toString()).contains("QUERY Capabilities");
		// An unvalidated request cannot forge a log line through its name or id.
		final HarnessTenantGraphQlRequest forged = new HarnessTenantGraphQlRequest(SUPER, HarnessCallOrigin.CONSOLE,
			HarnessGraphQlOperationType.MUTATION, QUERY, List.of("A\nINFO forged"), List.of("x\r\ny"), Map.of(),
			"203.0.113.7", "1\nINFO forged");
		assertThat(forged.toString()).doesNotContain("\n", "\r", "forged")
			.isEqualTo("HarnessTenantGraphQlRequest[origin=CONSOLE, MUTATION (invalid) field (invalid), variables=0, "
				+ "requestId=(invalid)]");
	}

	@Test
	void documentInvalidCarriesNothing() {
		assertThat(violations(HarnessTenantRelayAnswer.bare("U9000000000001", HarnessRelayOutcome.DOCUMENT_INVALID)))
			.isEmpty();
		assertThat(violations(new HarnessTenantRelayAnswer("U9000000000001", HarnessRelayOutcome.DOCUMENT_INVALID,
			List.of(Map.of("a", 1)), List.of()))).containsExactly("contentConsistentWithOutcome");
		assertThat(violations(new HarnessTenantRelayAnswer("U9000000000001", HarnessRelayOutcome.DOCUMENT_INVALID,
			List.of(), List.of(HarnessRelayRefusal.of(HarnessRelayRefusalCode.INTERNAL)))))
			.containsExactly("contentConsistentWithOutcome");
	}

	@Test
	void thePathIsWhereWebAndWebGlobalExpectIt() {
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.TENANT_GRAPHQL).isEqualTo("/harness/tenant-graphql");
	}
}
