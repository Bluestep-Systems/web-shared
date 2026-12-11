package dev.bluestep.harness.dto.saveflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The save flow wire (1.4.0, 1.6.0 for the entry-written event) under Jackson 3: every sample binds to its record, the record writes exactly the sample
 * back, the records validate, each event kind travels under web's GraphQL type name, a newer web's values and event
 * kinds bind as UNKNOWN, state and content agree, and the paths are where web and web-global expect them.
 */
class HarnessSaveFlowWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static final Class<?> WRITE = HarnessSaveFlowConfig.Write.class;

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.SAVE_FLOW_LIST_REQUEST, HarnessSaveFlowListRequest.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_PAGE_FOUND, HarnessSaveFlowPage.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_PAGE_TENANT_ABSENT, HarnessSaveFlowPage.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_HISTORY_FOUND, HarnessSaveFlowLookup.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_HISTORY_NOT_FOUND, HarnessSaveFlowLookup.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SETTINGS_FOUND, HarnessSaveFlowSettings.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SETTINGS_TENANT_ABSENT, HarnessSaveFlowSettings.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SET_REQUEST, HarnessSetSaveFlowRequest.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SET_CLEAR_REQUEST, HarnessSetSaveFlowRequest.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SET_SAVED, HarnessSetSaveFlowOutcome.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SET_STALE, HarnessSetSaveFlowOutcome.class),
		new Sample(HarnessWireSamples.SAVE_FLOW_SET_REFUSED, HarnessSetSaveFlowOutcome.class));

	static JsonNode tree(String json) {
		return MAPPER.readTree(json);
	}

	static HarnessSaveFlowHistory sampleHistory() {
		return MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_HISTORY_FOUND.json(), HarnessSaveFlowLookup.class).history()
			.getFirst();
	}

	static HarnessSaveFlowEntry entry(int seq) {
		return new HarnessSaveFlowEntry(seq, true, List.of("1000001___12"), List.of(), List.of("1000002___55"), List.of());
	}

	static HarnessEffectiveSaveFlow defaults() {
		return new HarnessEffectiveSaveFlow(List.of(), List.of(), true, List.of(), 1000, true, List.of(), List.of(),
			List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), 30, List.of());
	}

	@Test
	void everySampleBindsRoundTripsAndValidates() {
		for (Sample sample : SAMPLES) {
			Object bound = MAPPER.readValue(sample.wire().json(), sample.type());
			assertThat(tree(MAPPER.writeValueAsString(bound))).as(sample.wire().name())
				.isEqualTo(tree(sample.wire().json()));
			assertThat(VALIDATOR.validate(bound)).as(sample.wire().name()).isEmpty();
		}
	}

	@Test
	void everyEventKindTravelsUnderWebsGraphQlTypeName() {
		HarnessSaveFlowHistory history = sampleHistory();
		Set<Class<?>> kinds = history.events().stream().map(Object::getClass).collect(Collectors.toSet());
		Set<Class<?>> known = Stream.of(HarnessSaveFlowEvent.class.getPermittedSubclasses())
			.filter(kind -> kind != HarnessSaveFlowEvent.Unknown.class).collect(Collectors.toSet());
		assertThat(kinds).as("the sample carries every kind").isEqualTo(known);
		List<String> types = history.events().stream()
			.map(event -> tree(MAPPER.writeValueAsString(event)).get(HarnessSaveFlowEvent.TYPE).asString()).toList();
		assertThat(types).containsExactly("SaveFlowStarted", "SaveFlowStepStarted", "SaveFlowEntryJoined",
			"SaveFlowFormulaRan", "SaveFlowEntryJoined", "SaveFlowStepFinished", "SaveFlowEntryWritten",
			"SaveFlowOnDemand", "SaveFlowLimitHit", "SaveFlowEnded");
	}

	@Test
	void identifiersAndTimesAreTyped() {
		HarnessSaveFlowHistory history = sampleHistory();
		assertThat(history.id()).isEqualTo(UUID.fromString("6f1c2b0e-8d4a-4c3e-9b7f-0a1b2c3d4e5f"));
		assertThat(history.started()).isEqualTo(Instant.parse("2026-12-08T15:04:05.123Z"));
		assertThat(tree(MAPPER.writeValueAsString(history)).get("started").asString())
			.as("an instant travels as ISO-8601 text").isEqualTo("2026-12-08T15:04:05.123Z");
		HarnessSaveFlowEvent.EntryJoined joined = (HarnessSaveFlowEvent.EntryJoined) history.events().get(4);
		assertThat(joined.cause().getFirst().entry().seq()).isEqualTo(1);
		assertThat(joined.entry().entryId()).as("no id before a store gave it one").isEmpty();
		HarnessSetSaveFlowRequest set = MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_SET_REQUEST.json(),
			HarnessSetSaveFlowRequest.class);
		assertThat(set.actingUser()).isEqualTo(new HarnessActingUser(222_222L, 4242L));
		assertThat(set.saveFlow().getFirst().scope().getFirst().outcomes()).containsExactly(
			HarnessSaveFlowScopeOutcome.REFUSED, HarnessSaveFlowScopeOutcome.FAILED, HarnessSaveFlowScopeOutcome.SLOW);
	}

	@Test
	void theSetRequestCarriesTheSettingsAnswersOwnSaveFlow() {
		HarnessUnitSaveFlow unit = MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_SETTINGS_FOUND.json(),
			HarnessSaveFlowSettings.class).unit().getFirst();
		HarnessSetSaveFlowRequest set = MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_SET_REQUEST.json(),
			HarnessSetSaveFlowRequest.class);
		assertThat(set.saveFlow()).isEqualTo(unit.own());
		assertThat(set.expectedVersion()).isEqualTo(unit.version());
		assertThat(set.unitId()).isEqualTo(unit.unitId());
		assertThat(MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_SET_CLEAR_REQUEST.json(),
			HarnessSetSaveFlowRequest.class).saveFlow()).as("clearing sends none").isEmpty();
	}

	@Test
	void theWrittenEntryCarriesTheChangeHistoryVersion() {
		HarnessSaveFlowEvent.EntryWritten written = (HarnessSaveFlowEvent.EntryWritten) sampleHistory().events().get(6);
		assertThat(written.version()).containsExactly(7);
		JsonNode node = tree(MAPPER.writeValueAsString(written));
		assertThat(node.get("version").get(0).asInt()).isEqualTo(7);
		assertThat(node.propertyNames()).containsExactlyInAnyOrder("type", "atMs", "entry", "write", "version");
		assertThat(MAPPER.readValue(MAPPER.writeValueAsString(written), HarnessSaveFlowEvent.class)).isEqualTo(written);
	}

	@Test
	void aWrittenEntryWithoutAChangeHistoryVersionRoundTripsAsEmpty() {
		HarnessSaveFlowEvent.EntryWritten none = new HarnessSaveFlowEvent.EntryWritten(70.0, entry(1), HarnessSaveWrite.FIRST,
			List.of());
		String json = MAPPER.writeValueAsString(none);
		assertThat(tree(json).get("version").isEmpty()).isTrue();
		assertThat(MAPPER.readValue(json, HarnessSaveFlowEvent.class)).isEqualTo(none);
		assertThat(VALIDATOR.validate(none)).isEmpty();
		HarnessSaveFlowEvent absent = MAPPER.readValue("""
			{"type":"SaveFlowEntryWritten","atMs":70.0,"entry":{"seq":1,"visible":true,"formId":[],"formName":[],
			"recordId":[],"entryId":[]},"write":"FIRST","version":[]}""", HarnessSaveFlowEvent.class);
		assertThat(((HarnessSaveFlowEvent.EntryWritten) absent).version()).as("none written").isEmpty();
	}

	@Test
	void anOldWrittenEntryWithChangedFieldsStillReadsIgnoringThem() {
		HarnessSaveFlowEvent old = MAPPER.readValue("""
			{"type":"SaveFlowEntryWritten","atMs":70.0,"entry":{"seq":1,"visible":true,"formId":[],"formName":[],
			"recordId":[],"entryId":[]},"write":"FIRST","changedFieldsTracked":true,
			"changedFields":["status","signedBy"]}""", HarnessSaveFlowEvent.class);
		assertThat(old).isInstanceOf(HarnessSaveFlowEvent.EntryWritten.class);
		assertThat(((HarnessSaveFlowEvent.EntryWritten) old).version()).isEmpty();
		assertThat(tree(MAPPER.writeValueAsString(old)).propertyNames()).doesNotContain("changedFields",
			"changedFieldsTracked");
		HarnessSaveFlowConfig retired = MAPPER.readValue("""
			{"inheritsTrack":false,"track":["steps","changedFields"],"scope":[],"control":{"maxNewEntries":[],"maxChainDepth":[],"formulaTimeoutMs":[]},"retentionDays":[]}""",
			HarnessSaveFlowConfig.class);
		assertThat(retired.track()).containsExactly(HarnessSaveFlowTrack.STEPS, HarnessSaveFlowTrack.UNKNOWN);
		assertThat(VALIDATOR.validate(setRequest(retired))).as("a write refuses it").isNotEmpty();
	}

	@Test
	void anOldWrittenEntryBindsUnderAStrictMapper() {
		JsonMapper strict = JsonMapper.builder().enable(tools.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
		HarnessSaveFlowEvent old = strict.readValue("""
			{"type":"SaveFlowEntryWritten","atMs":70.0,"entry":{"seq":1,"visible":true,"formId":[],"formName":[],
			"recordId":[],"entryId":[]},"write":"FIRST","changedFieldsTracked":true,
			"changedFields":["status"]}""", HarnessSaveFlowEvent.class);
		assertThat(old).isInstanceOf(HarnessSaveFlowEvent.EntryWritten.class);
	}

	@Test
	void aNewerWebsHistoryStillReads() {
		HarnessSaveFlowLookup newer = MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_HISTORY_NEWER_EVENT.json(),
			HarnessSaveFlowLookup.class);
		HarnessSaveFlowHistory history = newer.history().getFirst();
		assertThat(history.trigger()).isEqualTo(HarnessSaveTrigger.UNRECOGNIZED);
		assertThat(history.events()).hasSize(2);
		assertThat(history.events().getLast()).isEqualTo(new HarnessSaveFlowEvent.Unknown(3.5));
		assertThat(VALIDATOR.validate(newer)).isEmpty();
	}

	@Test
	void anUnknownEventWithoutATimeReadsAsZero() {
		HarnessSaveFlowEvent event = MAPPER.readValue("""
			{"type":"SaveFlowFuture","detail":"x"}""", HarnessSaveFlowEvent.class);
		assertThat(event).isEqualTo(new HarnessSaveFlowEvent.Unknown(0));
		assertThat(MAPPER.readValue("""
			{"type":"SaveFlowFuture","atMs":null}""", HarnessSaveFlowEvent.class))
			.isEqualTo(new HarnessSaveFlowEvent.Unknown(0));
	}

	@Test
	void theSamplePagesCursorNamesItsLastHistory() {
		HarnessSaveFlowPage page = MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_PAGE_FOUND.json(),
			HarnessSaveFlowPage.class);
		HarnessSaveFlowHistory last = page.edges().getLast().node();
		String expected = last.started().getEpochSecond() + "." + last.started().getNano() + "." + last.id();
		String endCursor = page.endCursor().getFirst();
		assertThat(new String(Base64.getUrlDecoder().decode(endCursor), StandardCharsets.UTF_8))
			.as("web's cursor: epoch seconds, nanos, history id").isEqualTo(expected);
		assertThat(page.edges().getLast().cursor()).isEqualTo(endCursor);
	}

	@Test
	void aValueBindsByExactNameOrSpellingOnly() {
		for (String value : List.of("1", "graphql", " GRAPHQL", "", "BULK_EDIT")) {
			assertThat(HarnessSaveTrigger.fromWire(value)).as(value).isEqualTo(HarnessSaveTrigger.UNRECOGNIZED);
		}
		assertThat(HarnessSaveTrigger.fromWire("UNKNOWN")).as("web's own 'cannot tell' round-trips")
			.isEqualTo(HarnessSaveTrigger.UNKNOWN);
		assertThat(MAPPER.writeValueAsString(HarnessSaveTrigger.UNKNOWN)).isEqualTo("\"UNKNOWN\"");
		assertThat(MAPPER.readValue("\"MAX_CHAIN_DEPTH\"", HarnessSaveFlowLimit.class))
			.isEqualTo(HarnessSaveFlowLimit.MAX_CHAIN_DEPTH);
		assertThat(MAPPER.readValue("1", HarnessSaveOutcome.class)).as("never by ordinal")
			.isEqualTo(HarnessSaveOutcome.UNKNOWN);
		assertThat(MAPPER.readValue("\"entryJoins\"", HarnessSaveFlowTrack.class))
			.isEqualTo(HarnessSaveFlowTrack.ENTRY_JOINS);
		for (String spelling : List.of("ENTRY_JOINS", "entryjoins", "", "fieldValues", "changedFields")) {
			assertThat(HarnessSaveFlowTrack.fromWire(spelling)).as(spelling).isEqualTo(HarnessSaveFlowTrack.UNKNOWN);
		}
		assertThat(HarnessSaveFlowScopeOutcome.fromWire("SLOW")).isEqualTo(HarnessSaveFlowScopeOutcome.UNKNOWN);
		assertThat(MAPPER.writeValueAsString(HarnessSaveFlowScopeOutcome.SLOW)).isEqualTo("\"slow\"");
		assertThat(MAPPER.writeValueAsString(HarnessSaveFlowTrack.REFUSAL_MESSAGES)).isEqualTo("\"refusalMessages\"");
	}

	@Test
	void theWireCarriesExactlyTheseKeys() {
		assertThat(tree(MAPPER.writeValueAsString(HarnessSaveFlowListRequest.rootUnit())).propertyNames())
			.containsExactlyInAnyOrder("unitId", "includeSubUnits", "entryId", "outcome", "trigger", "since", "until",
				"minDurationMs", "first", "after");
		assertThat(tree(MAPPER.writeValueAsString(HarnessSaveFlowConfig.INHERIT_ALL)).propertyNames())
			.containsExactlyInAnyOrder("inheritsTrack", "track", "scope", "control", "retentionDays");
		assertThat(tree(MAPPER.writeValueAsString(sampleHistory())).propertyNames()).containsExactlyInAnyOrder("id",
			"started", "unitId", "actorId", "trigger", "outcome", "durationMs", "continuedFrom", "events");
		assertThat(tree(MAPPER.writeValueAsString(HarnessSaveFlowLookup.missing("U1", HarnessSaveFlowReadState.NOT_FOUND)))
			.propertyNames()).containsExactlyInAnyOrder("tenant", "state", "history");
	}

	@Test
	void stateAndContentAgree() {
		HarnessSaveFlowHistory history = sampleHistory();
		HarnessUnitSaveFlow unit = new HarnessUnitSaveFlow("111000___7", 3, List.of(), defaults());
		assertThat(VALIDATOR.validate(new HarnessSaveFlowLookup("U1", HarnessSaveFlowReadState.NOT_FOUND,
			List.of(history)))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowLookup("U1", HarnessSaveFlowReadState.FOUND, List.of())))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(HarnessSaveFlowLookup.found("U1", history))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowSettings("U1", HarnessSaveFlowReadState.TENANT_ABSENT,
			List.of(unit)))).isNotEmpty();
		assertThat(VALIDATOR.validate(HarnessSaveFlowSettings.found("U1", unit))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowPage("U1", HarnessSaveFlowReadState.FOUND, List.of(), true,
			List.of()))).as("a next page needs a cursor").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowPage("U1", HarnessSaveFlowReadState.FOUND, List.of(), false,
			List.of()))).as("an empty page").isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSetSaveFlowOutcome("U1", HarnessSetSaveFlowState.REFUSED, List.of(),
			List.of()))).as("a refusal says why").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSetSaveFlowOutcome("U1", HarnessSetSaveFlowState.SAVED, List.of(),
			List.of()))).as("a save shows the settings after it").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSetSaveFlowOutcome("U1", HarnessSetSaveFlowState.STALE_VERSION,
			List.of(unit), List.of()))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSetSaveFlowOutcome("U1", HarnessSetSaveFlowState.UNKNOWN,
			List.of(unit), List.of("x")))).as("UNKNOWN is held to nothing").isEmpty();
	}

	@Test
	void webOwnWriteRulesHold() {
		HarnessSaveFlowConfig retention = new HarnessSaveFlowConfig(true, List.of(), List.of(),
			HarnessSaveFlowControl.NONE, List.of(HarnessSaveFlowConfig.MAX_RETENTION_DAYS + 1));
		assertThat(VALIDATOR.validate(retention, WRITE)).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowConfig(true, List.of(HarnessSaveFlowTrack.STEPS), List.of(),
			HarnessSaveFlowControl.NONE, List.of()))).as("inheriting track lists none").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowConfig(false, List.of(), List.of(),
			HarnessSaveFlowControl.NONE, List.of()))).as("an empty track records nothing").isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowControl(List.of(0), List.of(), List.of()), WRITE))
			.isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowScope(true, List.of(HarnessSaveFlowScopeOutcome.SLOW),
			List.of(), true, List.of()))).isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowScope(false, List.of(), List.of(), true, List.of())))
			.as("a scope that keeps no outcome").isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSetSaveFlowRequest(new HarnessActingUser(222_222L, 0L), "111000___7",
			0, List.of()))).as("the acting user's key is a global user's").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowListRequest(List.of(), false, List.of(), List.of(), List.of(),
			List.of(Instant.parse("2026-12-09T00:00:00Z")), List.of(Instant.parse("2026-12-01T00:00:00Z")), List.of(),
			List.of(), List.of()))).as("since before until").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowListRequest(List.of(), false, List.of(), List.of(), List.of(),
			List.of(), List.of(), List.of(), List.of(HarnessSaveFlowListRequest.MAX_FIRST + 1), List.of())))
			.as("at most a full page").isNotEmpty();
		assertThat(VALIDATOR.validate(HarnessSaveFlowListRequest.rootUnit())).isEmpty();
	}

	@Test
	void anEntryAndAnEventAreHeldToTheirOwnRules() {
		assertThat(VALIDATOR.validate(entry(1))).isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowEntry(2, false, List.of(), List.of(), List.of(), List.of())))
			.as("a hidden entry, by number only").isEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowEntry(2, false, List.of("1000001___12"), List.of(), List.of(),
			List.of()))).as("a hidden entry names nothing").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowEntry(0, true, List.of("1000001___12"), List.of(),
			List.of("1000002___55"), List.of()))).as("numbered from 1").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowEvent.EntryWritten(1.0, entry(1), HarnessSaveWrite.FIRST,
			List.of(-1)))).as("a version is never negative").isNotEmpty();
		assertThat(VALIDATOR.validate(new HarnessSaveFlowEvent.StepFinished(1.0, HarnessSaveStep.FIRST_SAVE,
			List.of(), 1, List.of(1.0, 2.0)))).as("at most one duration").isNotEmpty();
		assertThatThrownBy(() -> new HarnessSaveFlowEvent.Started(0.0, List.of(), HarnessSaveTrigger.GRAPHQL, null))
			.isInstanceOf(NullPointerException.class);
	}

	@Test
	void theSaveFlowPathsAreOneOperationWithFourSubPaths() {
		assertThat(HarnessPaths.SAVE_FLOW).isEqualTo("save-flow");
		List<String> subPaths = List.of(HarnessPaths.SAVE_FLOW_HISTORIES, HarnessPaths.SAVE_FLOW_HISTORY,
			HarnessPaths.SAVE_FLOW_SETTINGS, HarnessPaths.SAVE_FLOW_SET_SETTINGS);
		assertThat(subPaths).containsExactly("histories", "history", "settings", "set-settings").doesNotHaveDuplicates();
		assertThat(subPaths).allMatch(segment -> segment.matches("^[a-z]+(-[a-z]+)*$"));
		assertThat(List.of(HarnessPaths.TENANT_KNOWLEDGE_BASE_ROWS, HarnessPaths.ORGANIZATION_ADMINISTRATORS,
			HarnessPaths.PACKAGE_PROMOTION)).doesNotContain(HarnessPaths.SAVE_FLOW);
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.SAVE_FLOW + "/U9000000000001/"
			+ HarnessPaths.SAVE_FLOW_HISTORY + "?" + HarnessPaths.SAVE_FLOW_ID_PARAM + "=x")
			.isEqualTo("/harness/save-flow/U9000000000001/history?id=x");
		assertThat(HarnessPaths.SAVE_FLOW_UNIT_PARAM).isEqualTo("unit");
	}

	static HarnessSaveFlowConfig outOfBounds() {
		return new HarnessSaveFlowConfig(false, List.of(HarnessSaveFlowTrack.STEPS), List.of(),
			new HarnessSaveFlowControl(List.of(0), List.of(), List.of()), List.of(9999));
	}

	static HarnessSetSaveFlowRequest setRequest(HarnessSaveFlowConfig config) {
		return new HarnessSetSaveFlowRequest(new HarnessActingUser(222_222L, 4242L), "111000___7", 3, List.of(config));
	}

	@Test
	void anUnrecognisedTriggerIsNotWebsUnknown() {
		HarnessSaveFlowListRequest unknown = new HarnessSaveFlowListRequest(List.of(), false, List.of(), List.of(),
			List.of(HarnessSaveTrigger.UNKNOWN), List.of(), List.of(), List.of(), List.of(), List.of());
		assertThat(VALIDATOR.validate(unknown)).as("web takes UNKNOWN as a filter").isEmpty();
		HarnessSaveFlowListRequest unrecognised = MAPPER.readValue("""
			{"unitId":[],"includeSubUnits":false,"entryId":[],"outcome":[],"trigger":["BULK_EDIT"],"since":[],
			"until":[],"minDurationMs":[],"first":[],"after":[]}""", HarnessSaveFlowListRequest.class);
		assertThat(unrecognised.trigger()).containsExactly(HarnessSaveTrigger.UNRECOGNIZED);
		assertThat(VALIDATOR.validate(unrecognised)).as("a request cannot ask for it").isNotEmpty();
		HarnessSaveFlowHistory history = MAPPER.readValue(HarnessWireSamples.SAVE_FLOW_HISTORY_NEWER_EVENT.json(),
			HarnessSaveFlowLookup.class).history().getFirst();
		assertThat(history.trigger()).isEqualTo(HarnessSaveTrigger.UNRECOGNIZED);
		assertThat(VALIDATOR.validate(history)).as("a response may carry it").isEmpty();
	}

	@Test
	void unrecognisedValuesAreRefusedOnlyInASetRequest() {
		HarnessSaveFlowConfig track = new HarnessSaveFlowConfig(false, List.of(HarnessSaveFlowTrack.UNKNOWN),
			List.of(), HarnessSaveFlowControl.NONE, List.of());
		HarnessSaveFlowConfig scope = new HarnessSaveFlowConfig(true, List.of(), List.of(new HarnessSaveFlowScope(false,
			List.of(HarnessSaveFlowScopeOutcome.UNKNOWN), List.of(), true, List.of())), HarnessSaveFlowControl.NONE,
			List.of());
		for (HarnessSaveFlowConfig config : List.of(track, scope)) {
			assertThat(VALIDATOR.validate(setRequest(config))).isNotEmpty();
			assertThat(VALIDATOR.validate(config)).as("a stored one reads").isEmpty();
		}
	}

	@Test
	void aReadAnswerToleratesWhatAWriteRefuses() {
		HarnessEffectiveSaveFlow effective = new HarnessEffectiveSaveFlow(List.of(), List.of(), true, List.of(), 0, true,
			List.of(), List.of(), List.of(0), List.of("U1"), List.of(), List.of(), List.of(), List.of(), 9999,
			List.of("U1"));
		HarnessSaveFlowConfig own = outOfBounds();
		HarnessUnitSaveFlow unit = new HarnessUnitSaveFlow("111000___7", 3, List.of(own), effective);
		assertThat(VALIDATOR.validate(HarnessSaveFlowSettings.found("U1", unit))).as("a read answer").isEmpty();
		assertThat(VALIDATOR.validate(setRequest(own))).as("the same setting in a set request").isNotEmpty();
		assertThat(VALIDATOR.validate(setRequest(HarnessSaveFlowConfig.INHERIT_ALL))).isEmpty();
		HarnessSaveFlowConfig retentionOnly = new HarnessSaveFlowConfig(true, List.of(), List.of(),
			HarnessSaveFlowControl.NONE, List.of(9999));
		assertThat(VALIDATOR.validate(setRequest(retentionOnly))).as("retention alone").hasSize(1);
		assertThat(VALIDATOR.validate(retentionOnly)).isEmpty();
	}

	@Test
	void aSetRequestRefusesRepeatedValuesAndAReadAnswerDoesNot() {
		HarnessSaveFlowScope scope = new HarnessSaveFlowScope(false,
			List.of(HarnessSaveFlowScopeOutcome.SLOW, HarnessSaveFlowScopeOutcome.SLOW), List.of(), false,
			List.of("f1", "f1"));
		HarnessSaveFlowConfig duplicateTrack = new HarnessSaveFlowConfig(false,
			List.of(HarnessSaveFlowTrack.STEPS, HarnessSaveFlowTrack.STEPS), List.of(), HarnessSaveFlowControl.NONE,
			List.of());
		HarnessSaveFlowConfig duplicateScope = new HarnessSaveFlowConfig(true, List.of(), List.of(scope),
			HarnessSaveFlowControl.NONE, List.of());
		HarnessSaveFlowScope outcomesOnly = new HarnessSaveFlowScope(false,
			List.of(HarnessSaveFlowScopeOutcome.SLOW, HarnessSaveFlowScopeOutcome.SLOW), List.of(), true, List.of());
		HarnessSaveFlowScope formsOnly = new HarnessSaveFlowScope(true, List.of(), List.of(), false,
			List.of("f1", "f1"));
		for (HarnessSaveFlowConfig config : List.of(duplicateTrack, duplicateScope,
			new HarnessSaveFlowConfig(true, List.of(), List.of(outcomesOnly), HarnessSaveFlowControl.NONE, List.of()),
			new HarnessSaveFlowConfig(true, List.of(), List.of(formsOnly), HarnessSaveFlowControl.NONE, List.of()))) {
			assertThat(VALIDATOR.validate(setRequest(config))).as("write: %s", config).isNotEmpty();
			HarnessUnitSaveFlow unit = new HarnessUnitSaveFlow("111000___7", 3, List.of(config), defaults());
			assertThat(VALIDATOR.validate(HarnessSaveFlowSettings.found("U1", unit))).as("read: %s", config).isEmpty();
		}
	}
}
