package dev.bluestep.harness.dto.repositories;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.packagepromotion.HarnessActingUser;
import dev.bluestep.harness.dto.tenantprovisioning.HarnessResellerKey;
import dev.bluestep.harness.testing.HarnessWireSamples;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The repositories wire under Jackson 3: every sample binds to its record, the record writes exactly the sample back,
 * the records validate, a newer web's values bind as UNKNOWN, state and content agree, refusals map onto Console's,
 * ids address only what they name, and the paths are where web and web-global expect them.
 */
class HarnessRepositoriesWireTest {

	static final JsonMapper MAPPER = JsonMapper.builder().build();

	static final Validator VALIDATOR = Validation.byDefaultProvider().configure()
		.messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory().getValidator();

	static final String T1 = "U9000000000001";

	static final HarnessActingUser USER = new HarnessActingUser(222_222L, 4242L);

	static final HarnessResellerKey RESELLER = new HarnessResellerKey(111_222L, 7831L);

	static final String SHA = "1f2e3d4c5b6a79881726354a5b6c7d8e9f001122";

	record Sample(HarnessWireSamples wire, Class<?> type) {
	}

	static final List<Sample> SAMPLES = List.of(
		new Sample(HarnessWireSamples.REPOSITORIES_SEGMENTS_FOUND, HarnessRepositorySegments.class),
		new Sample(HarnessWireSamples.REPOSITORIES_SEGMENTS_FORGE_UNAVAILABLE, HarnessRepositorySegments.class),
		new Sample(HarnessWireSamples.REPOSITORIES_LIST_REQUEST, HarnessRepositoryListRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_PAGE_SCRIPTS, HarnessRepositoryPage.class),
		new Sample(HarnessWireSamples.REPOSITORIES_PAGE_GENERAL, HarnessRepositoryPage.class),
		new Sample(HarnessWireSamples.REPOSITORIES_PAGE_KNOWLEDGE_BASES, HarnessRepositoryPage.class),
		new Sample(HarnessWireSamples.REPOSITORIES_PAGE_TENANT_ABSENT, HarnessRepositoryPage.class),
		new Sample(HarnessWireSamples.REPOSITORIES_TREE_REQUEST, HarnessRepositoryTreeRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_TREE_FOUND, HarnessRepositoryTree.class),
		new Sample(HarnessWireSamples.REPOSITORIES_TREE_NOT_FOUND, HarnessRepositoryTree.class),
		new Sample(HarnessWireSamples.REPOSITORIES_FILE_REQUEST, HarnessRepositoryFileRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_FILE_TEXT, HarnessRepositoryFileLookup.class),
		new Sample(HarnessWireSamples.REPOSITORIES_FILE_BINARY, HarnessRepositoryFileLookup.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_REQUEST, HarnessCreateGeneralRepositoryRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CHANGED, HarnessRepositoryWriteOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_UPDATE_REQUEST, HarnessUpdateGeneralRepositoryRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_UPDATE_REFUSED, HarnessRepositoryWriteOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_REQUEST, HarnessDeleteGeneralRepositoryRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_UNCHANGED, HarnessRepositoryWriteOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DEPLOY_REQUEST, HarnessDeployGitSiteRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DEPLOY_CHANGED, HarnessDeployGitSiteOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DEPLOY_REFUSED, HarnessDeployGitSiteOutcome.class));

	static JsonNode tree(String json) {
		return MAPPER.readTree(json);
	}

	static List<String> violations(Object value) {
		return VALIDATOR.validate(value).stream().map(ConstraintViolation::getPropertyPath).map(Object::toString)
			.sorted().toList();
	}

	static HarnessRepository general(String name) {
		return new HarnessRepository(HarnessRepositoryId.of(HarnessRepositoryKind.GENERAL, name),
			HarnessRepositoryKind.GENERAL, List.of(name), "U1-general", List.of(), List.of(), List.of(), List.of(),
			List.of("https://demo.example.bluestep.net/git/general/" + name + ".git"), List.of("master"),
			List.of(false), List.of(Instant.parse("2026-12-01T10:00:00Z")), List.of(1L), HarnessRepositoryHealth.OK,
			List.of());
	}

	static HarnessRepository missingScript() {
		return new HarnessRepository(HarnessRepositoryId.of(HarnessRepositoryKind.SCRIPT, "530021___46481"),
			HarnessRepositoryKind.SCRIPT, List.of(), "U1-system", List.of("Visit reminder"), List.of(), List.of(),
			List.of(HarnessScriptPublishMode.GIT), List.of(), List.of(), List.of(), List.of(), List.of(),
			HarnessRepositoryHealth.MISSING, List.of());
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
	void everyRepositoriesSampleIsUnderTest() {
		List<HarnessWireSamples> covered = SAMPLES.stream().map(Sample::wire).toList();
		assertThat(List.of(HarnessWireSamples.values())).filteredOn(s -> s.name().startsWith("REPOSITORIES_"))
			.filteredOn(s -> s != HarnessWireSamples.REPOSITORIES_PAGE_NEWER).allMatch(covered::contains);
	}

	@Test
	void theSamplesSayWhatTheyClaim() {
		HarnessRepositoryPage scripts = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_PAGE_SCRIPTS.json(),
			HarnessRepositoryPage.class);
		assertThat(scripts.items()).extracting(HarnessRepository::health).containsExactly(HarnessRepositoryHealth.OK,
			HarnessRepositoryHealth.OK, HarnessRepositoryHealth.MISSING, HarnessRepositoryHealth.ORPHAN);
		assertThat(scripts.items().get(2).name()).as("a MISSING row has no forge name").isEmpty();
		assertThat(scripts.items().get(2).id().name()).as("its id names what it would be").isEqualTo("530021___46481");
		assertThat(scripts.items().getFirst().updatedAt()).containsExactly(Instant.parse("2026-12-08T15:04:05Z"));
		HarnessRepositoryPage kbs = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_PAGE_KNOWLEDGE_BASES.json(),
			HarnessRepositoryPage.class);
		assertThat(kbs.items().getFirst().knowledgeBaseId())
			.containsExactly(UUID.fromString("3f2b8c1e-5d6a-4e7b-8c9d-0e1f2a3b4c5d"));
		assertThat(kbs.items().getLast().cloneUrl()).as("no git route serves schema history").isEmpty();
		HarnessRepositoryPage general = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_PAGE_GENERAL.json(),
			HarnessRepositoryPage.class);
		assertThat(general.items().getLast().health()).isEqualTo(HarnessRepositoryHealth.BROKEN_GITSITE);
		assertThat(general.items().getFirst().gitSites()).extracting(HarnessGitSiteRef::id).containsExactly("612001___3");
		HarnessRepositoryFileLookup text = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_FILE_TEXT.json(),
			HarnessRepositoryFileLookup.class);
		assertThat(text.file().getFirst().text().getFirst().getBytes(java.nio.charset.StandardCharsets.UTF_8))
			.hasSize((int) text.file().getFirst().size());
		HarnessCreateGeneralRepositoryRequest create = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_CREATE_REQUEST.json(), HarnessCreateGeneralRepositoryRequest.class);
		assertThat(create.actor()).isEqualTo(HarnessRepositoryActor.resellerUser(USER, RESELLER));
	}

	@Test
	void aNewerWebsPageStillReads() {
		HarnessRepositoryPage newer = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_PAGE_NEWER.json(),
			HarnessRepositoryPage.class);
		HarnessRepository unknownKind = newer.items().getFirst();
		assertThat(unknownKind.kind()).isEqualTo(HarnessRepositoryKind.UNKNOWN);
		assertThat(unknownKind.id().kind()).isEqualTo(HarnessRepositoryKind.UNKNOWN);
		assertThat(unknownKind.health()).isEqualTo(HarnessRepositoryHealth.UNKNOWN);
		HarnessRepository script = newer.items().getLast();
		assertThat(script.publishMode()).containsExactly(HarnessScriptPublishMode.UNKNOWN);
		assertThat(script.health()).isEqualTo(HarnessRepositoryHealth.UNKNOWN);
		assertThat(violations(newer)).isEmpty();
		assertThat(violations(new HarnessRepositoryTreeRequest(unknownKind.id(), List.of())))
			.as("a request cannot name a kind web does not know").containsExactly("idKindKnown");
	}

	@Test
	void aValueBindsByExactNameOnly() {
		for (String value : List.of("general", " GENERAL", "", "0", "KnowledgeBase")) {
			assertThat(HarnessRepositoryKind.fromWire(value)).as(value).isEqualTo(HarnessRepositoryKind.UNKNOWN);
		}
		assertThat(MAPPER.readValue("0", HarnessRepositoryHealth.class)).as("never by ordinal")
			.isEqualTo(HarnessRepositoryHealth.UNKNOWN);
		assertThat(MAPPER.readValue("\"BROKEN_CUSTOM_APP\"", HarnessRepositoryHealth.class))
			.as("Console's name is not the wire's").isEqualTo(HarnessRepositoryHealth.UNKNOWN);
		assertThat(MAPPER.readValue("\"gitsite-references\"", HarnessRepositoryRefusalCode.class))
			.as("the wire carries the constant, not Console's reason").isEqualTo(HarnessRepositoryRefusalCode.UNKNOWN);
		assertThat(HarnessRepositoryReadState.fromWire("FOUND")).isEqualTo(HarnessRepositoryReadState.FOUND);
		assertThat(HarnessRepositoryWriteState.fromWire("DELETED")).isEqualTo(HarnessRepositoryWriteState.UNKNOWN);
		assertThat(HarnessRepositoryActorRole.fromWire("ORG_ADMIN")).isEqualTo(HarnessRepositoryActorRole.UNKNOWN);
		assertThat(HarnessScriptPublishMode.fromWire("git")).isEqualTo(HarnessScriptPublishMode.UNKNOWN);
	}

	@Test
	void everyRefusalMapsOntoAConsoleRefusal() {
		assertThat(HarnessRepositoryRefusalCode.GITSITE_REFERENCES.consoleCode()).contains("CONFLICT");
		assertThat(HarnessRepositoryRefusalCode.GITSITE_REFERENCES.reason()).contains("gitsite-references");
		assertThat(HarnessRepositoryRefusalCode.NAME_TAKEN.reason()).contains("name-taken");
		assertThat(HarnessRepositoryRefusalCode.BRANCH_MISSING.consoleCode()).contains("CONFLICT");
		assertThat(HarnessRepositoryRefusalCode.BRANCH_MISSING.reason()).contains("branch-missing");
		assertThat(HarnessRepositoryRefusalCode.REPOSITORY_EMPTY.consoleCode()).contains("PRECONDITION");
		assertThat(HarnessRepositoryRefusalCode.REPOSITORY_EMPTY.reason()).contains("repository-empty");
		assertThat(HarnessRepositoryRefusalCode.FORGE_UNAVAILABLE.consoleCode()).contains("UNAVAILABLE");
		assertThat(HarnessRepositoryRefusalCode.FORGE_UNAVAILABLE.reason()).contains("forge-unavailable");
		assertThat(HarnessRepositoryRefusalCode.INVALID_REQUEST.consoleCode()).contains("PRECONDITION");
		assertThat(HarnessRepositoryRefusalCode.INVALID_REQUEST.reason()).contains("invalid-request");
		for (HarnessRepositoryRefusalCode code : HarnessRepositoryRefusalCode.values()) {
			if (code == HarnessRepositoryRefusalCode.UNKNOWN) {
				assertThat(code.consoleCode()).isEmpty();
				assertThat(code.reason()).isEmpty();
			}
			else {
				assertThat(code.consoleCode()).as(code.name()).get()
					.isIn("CONFLICT", "PRECONDITION", "UNAVAILABLE");
				assertThat(code.reason()).as(code.name()).get().asString().matches("^[a-z]+(-[a-z]+)*$");
			}
		}
		HarnessDeployGitSiteOutcome refused = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_DEPLOY_REFUSED.json(),
			HarnessDeployGitSiteOutcome.class);
		assertThat(refused.refusal().getFirst().field()).containsExactly("ref");
	}

	@Test
	void aFieldIsNamedExactlyForAnInvalidRequest() {
		assertThat(violations(HarnessRepositoryRefusal.invalid("ref", "No such ref."))).isEmpty();
		assertThat(violations(new HarnessRepositoryRefusal(HarnessRepositoryRefusalCode.INVALID_REQUEST, List.of(),
			"x"))).containsExactly("fieldConsistentWithCode");
		assertThat(violations(new HarnessRepositoryRefusal(HarnessRepositoryRefusalCode.NAME_TAKEN, List.of("name"),
			"x"))).containsExactly("fieldConsistentWithCode");
		assertThat(violations(HarnessRepositoryRefusal.invalid("Ref", "x"))).containsExactly("field[0].<list element>");
		assertThat(violations(HarnessRepositoryRefusal.of(HarnessRepositoryRefusalCode.NAME_TAKEN, "two\nlines")))
			.as("one line").containsExactly("message");
	}

	@Test
	void anIdNamesAKindAndOneForgeSafeSegment() {
		HarnessRepositoryId id = HarnessRepositoryId.of(HarnessRepositoryKind.KNOWLEDGE_BASE, "kb-handbook");
		assertThat(id.value()).isEqualTo("KNOWLEDGE_BASE:kb-handbook");
		assertThat(id.kind()).isEqualTo(HarnessRepositoryKind.KNOWLEDGE_BASE);
		assertThat(id.name()).isEqualTo("kb-handbook");
		assertThat(MAPPER.writeValueAsString(id)).as("a bare string").isEqualTo("\"KNOWLEDGE_BASE:kb-handbook\"");
		assertThat(MAPPER.readValue("\"SCRIPT:530021___46479\"", HarnessRepositoryId.class).kind())
			.isEqualTo(HarnessRepositoryKind.SCRIPT);
		for (String hostile : List.of("", "GENERAL", "GENERAL:", ":portal", "general:portal", "GENERAL:..",
				"GENERAL:.", "GENERAL:a/b", "GENERAL:../U2-general/x", "GENERAL:U2-general/portal", "GENERAL:a%2fb",
				"GENERAL:portal.git", "GENERAL:a b", "GENERAL:a\nb", "GENERAL:portal\n", "GENERAL:a\u0000",
				"GENERAL:" + "a".repeat(101), "GENERAL:U1:portal", "U1-general:portal", "GENERAL:a\\b")) {
			assertThatThrownBy(() -> new HarnessRepositoryId(hostile)).as(hostile)
				.isInstanceOf(IllegalArgumentException.class);
			assertThatThrownBy(() -> MAPPER.readValue(MAPPER.writeValueAsString(hostile), HarnessRepositoryId.class))
				.as(hostile).isInstanceOf(RuntimeException.class);
		}
		assertThatThrownBy(() -> HarnessRepositoryId.of(HarnessRepositoryKind.UNKNOWN, "x"))
			.isInstanceOf(IllegalArgumentException.class);
		assertThat(new HarnessRepositoryId("FUTURE_KIND:x").isKnownKind()).isFalse();
	}

	@Test
	void stateAndContentAgree() {
		assertThat(violations(new HarnessRepositorySegments(T1, HarnessRepositoryReadState.FOUND, List.of())))
			.as("FOUND counts every kind").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessRepositorySegment(HarnessRepositoryKind.GENERAL, 1, 2)))
			.containsExactly("attentionWithinTotal");
		assertThat(violations(HarnessRepositorySegments.without(T1, HarnessRepositoryReadState.TENANT_ABSENT))).isEmpty();
		assertThat(violations(new HarnessRepositoryPage(T1, HarnessRepositoryReadState.CURSOR_INVALID,
			List.of(general("a")), 1, List.of()))).containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessRepositoryPage(T1, HarnessRepositoryReadState.FOUND, List.of(general("a")), 0,
			List.of()))).as("no more items than the total").containsExactly("contentConsistentWithState");
		assertThat(violations(HarnessRepositoryPage.without(T1, HarnessRepositoryReadState.CURSOR_INVALID))).isEmpty();
		assertThat(violations(new HarnessRepositoryTree(T1, HarnessRepositoryReadState.FOUND, List.of("master"),
			List.of(), List.of(), false))).as("FOUND names the commit").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessRepositoryTree(T1, HarnessRepositoryReadState.FOUND, List.of("master"),
			List.of(SHA), List.of(), true))).as("a cut is a full answer").containsExactly("contentConsistentWithState");
		assertThat(violations(HarnessRepositoryTree.without(T1, HarnessRepositoryReadState.NOT_FOUND))).isEmpty();
		assertThat(violations(new HarnessRepositoryFileLookup(T1, HarnessRepositoryReadState.FOUND, List.of())))
			.containsExactly("contentConsistentWithState");
		assertThat(violations(HarnessRepositoryWriteOutcome.refused(T1, HarnessRepositoryRefusal.of(
			HarnessRepositoryRefusalCode.FORGE_UNAVAILABLE, "BlueStep Git couldn't be reached.")))).isEmpty();
		assertThat(violations(new HarnessRepositoryWriteOutcome(T1, HarnessRepositoryWriteState.REFUSED, List.of(),
			List.of()))).as("a refusal says why").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessRepositoryWriteOutcome(T1, HarnessRepositoryWriteState.CHANGED,
			List.of(missingScript()), List.of()))).as("a write answers a general repository")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessRepositoryWriteOutcome(T1, HarnessRepositoryWriteState.UNKNOWN,
			List.of(missingScript()), List.of()))).as("UNKNOWN is held to nothing").isEmpty();
		assertThat(violations(new HarnessDeployGitSiteOutcome(T1, HarnessRepositoryWriteState.CHANGED, List.of(),
			List.of()))).as("a deploy names its site").containsExactly("contentConsistentWithState");
	}

	@Test
	void aRowAgreesWithItself() {
		assertThat(violations(general("portal"))).isEmpty();
		assertThat(violations(missingScript())).isEmpty();
		HarnessRepository otherName = new HarnessRepository(HarnessRepositoryId.of(HarnessRepositoryKind.GENERAL, "a"),
			HarnessRepositoryKind.GENERAL, List.of("b"), "U1-general", List.of(), List.of(), List.of(), List.of(),
			List.of(), List.of(), List.of(), List.of(), List.of(), HarnessRepositoryHealth.OK, List.of());
		assertThat(violations(otherName)).as("the id names the row").containsExactly("consistent");
		HarnessRepository otherKind = new HarnessRepository(HarnessRepositoryId.of(HarnessRepositoryKind.SCRIPT, "a"),
			HarnessRepositoryKind.GENERAL, List.of("a"), "U1-general", List.of(), List.of(), List.of(), List.of(),
			List.of(), List.of(), List.of(), List.of(), List.of(), HarnessRepositoryHealth.OK, List.of());
		assertThat(violations(otherKind)).containsExactly("consistent");
		HarnessRepository missingWithFacts = new HarnessRepository(missingScript().id(), HarnessRepositoryKind.SCRIPT,
			List.of(), "U1-system", List.of(), List.of(), List.of(), List.of(), List.of(), List.of("master"), List.of(),
			List.of(), List.of(), HarnessRepositoryHealth.MISSING, List.of());
		assertThat(violations(missingWithFacts)).as("MISSING has no forge facts").containsExactly("consistent");
		HarnessRepository generalWithMode = new HarnessRepository(general("a").id(), HarnessRepositoryKind.GENERAL,
			List.of("a"), "U1-general", List.of(), List.of(), List.of(), List.of(HarnessScriptPublishMode.GIT),
			List.of(), List.of(), List.of(), List.of(), List.of(), HarnessRepositoryHealth.OK, List.of());
		assertThat(violations(generalWithMode)).as("only a script publishes").containsExactly("consistent");
	}

	@Test
	void theActorCarriesRoleAndResellerForTheAudit() {
		assertThat(violations(HarnessRepositoryActor.superUser(USER))).isEmpty();
		assertThat(violations(HarnessRepositoryActor.resellerUser(USER, RESELLER))).isEmpty();
		assertThat(violations(new HarnessRepositoryActor(USER, HarnessRepositoryActorRole.RESELLER, List.of())))
			.as("a reseller user names their reseller").containsExactly("roleConsistent");
		assertThat(violations(new HarnessRepositoryActor(USER, HarnessRepositoryActorRole.SUPER, List.of(RESELLER))))
			.as("a super user names none").containsExactly("roleConsistent");
		assertThat(violations(new HarnessRepositoryActor(USER, HarnessRepositoryActorRole.UNKNOWN, List.of())))
			.containsExactly("roleConsistent");
		assertThat(violations(new HarnessRepositoryActor(new HarnessActingUser(999L, 1L),
			HarnessRepositoryActorRole.SUPER, List.of()))).as("a global user's key").containsExactly("roleConsistent");
		assertThat(violations(new HarnessRepositoryActor(USER, HarnessRepositoryActorRole.RESELLER,
			List.of(new HarnessResellerKey(1L, 7831L))))).as("a reseller's key").containsExactly("roleConsistent");
		assertThat(violations(new HarnessCreateGeneralRepositoryRequest(new HarnessRepositoryActor(USER,
			HarnessRepositoryActorRole.RESELLER, List.of()), "scratch"))).containsExactly("actor.roleConsistent");
		JsonNode node = tree(MAPPER.writeValueAsString(HarnessRepositoryActor.resellerUser(USER, RESELLER)));
		assertThat(node.propertyNames()).containsExactlyInAnyOrder("user", "role", "reseller");
	}

	@Test
	void requestsAreHeldToTheSharedRules() {
		HarnessRepositoryActor actor = HarnessRepositoryActor.superUser(USER);
		assertThat(violations(new HarnessCreateGeneralRepositoryRequest(actor, "Portal"))).containsExactly("name");
		assertThat(violations(new HarnessCreateGeneralRepositoryRequest(actor, "530021___46479")))
			.as("never script-shaped").containsExactly("name");
		assertThat(violations(new HarnessUpdateGeneralRepositoryRequest(actor, "portal", List.of("a.git"),
			List.of("../main")))).containsExactly("defaultBranch[0].<list element>", "newName[0].<list element>");
		assertThat(violations(new HarnessUpdateGeneralRepositoryRequest(actor, "portal", List.of(), List.of())))
			.as("changing nothing is UNCHANGED, not invalid").isEmpty();
		assertThat(violations(new HarnessDeleteGeneralRepositoryRequest(actor, "../x"))).containsExactly("name");
		HarnessRepositoryId id = HarnessRepositoryId.of(HarnessRepositoryKind.GENERAL, "portal");
		assertThat(violations(new HarnessRepositoryFileRequest(id, SHA.toUpperCase(java.util.Locale.ROOT), "/etc/passwd")))
			.containsExactly("path", "sha");
		assertThat(violations(new HarnessRepositoryFileRequest(id, SHA, "a/../../b"))).containsExactly("path");
		assertThat(violations(new HarnessRepositoryTreeRequest(id, List.of("-x")))).containsExactly("ref[0].<list element>");
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of("612001___3"),
			List.of("New"), "master", "index.html"))).as("one site, not two").containsExactly("oneSite");
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of(), List.of(), "master",
			"index.html"))).as("one site, not none").containsExactly("oneSite");
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of("U2.612001___3"), List.of(),
			"a..b", "../index.html"))).as("a site of this tenant, by key only")
			.containsExactly("indexPath", "ref", "siteId[0].<list element>");
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of(), List.of(" padded"),
			"master", "index.html"))).containsExactly("siteName[0].<list element>");
	}

	@Test
	void firstIsCappedAtOneHundred() {
		assertThat(HarnessRepositoryListRequest.MAX_FIRST).isEqualTo(100);
		assertThat(violations(new HarnessRepositoryListRequest(HarnessRepositoryKind.GENERAL, List.of(), List.of(101),
			List.of()))).containsExactly("first[0].<list element>");
		assertThat(violations(new HarnessRepositoryListRequest(HarnessRepositoryKind.GENERAL, List.of(), List.of(0),
			List.of()))).containsExactly("first[0].<list element>");
		assertThat(violations(new HarnessRepositoryListRequest(HarnessRepositoryKind.GENERAL, List.of(), List.of(100),
			List.of()))).isEmpty();
		assertThat(HarnessRepositoryListRequest.firstPage(HarnessRepositoryKind.SCRIPT).pageSize()).isEqualTo(50);
		assertThat(violations(HarnessRepositoryListRequest.firstPage(HarnessRepositoryKind.UNKNOWN)))
			.containsExactly("kindKnown");
		assertThat(violations(new HarnessRepositoryListRequest(HarnessRepositoryKind.GENERAL, List.of("a\u0000"),
			List.of(), List.of("not a cursor")))).containsExactly("after[0].<list element>", "search[0].<list element>");
		List<HarnessRepository> page = java.util.stream.IntStream.range(0, 101).mapToObj(i -> general("r" + i)).toList();
		assertThat(violations(new HarnessRepositoryPage(T1, HarnessRepositoryReadState.FOUND, page, 101, List.of("x"))))
			.as("web never serves more").containsExactly("items");
	}

	@Test
	void aTreeIsCutAtTenThousand() {
		assertThat(HarnessRepositoryTree.MAX_ENTRIES).isEqualTo(10_000);
		List<HarnessRepositoryTreeEntry> entries = java.util.stream.IntStream.range(0, 10_001)
			.mapToObj(i -> new HarnessRepositoryTreeEntry("f" + i, SHA)).toList();
		assertThat(violations(new HarnessRepositoryTree(T1, HarnessRepositoryReadState.FOUND, List.of("master"),
			List.of(SHA), entries, true))).as("never more, and a cut answer is exactly full")
			.containsExactly("contentConsistentWithState", "entries");
		assertThat(violations(new HarnessRepositoryTree(T1, HarnessRepositoryReadState.FOUND, List.of("master"),
			List.of(SHA), entries.subList(0, 10_000), true))).isEmpty();
	}

	@Test
	void textTravelsOnlyForATextFileWithinTheLimit() {
		assertThat(violations(new HarnessRepositoryFile("a.txt", 3, List.of("abc"), false))).isEmpty();
		assertThat(violations(new HarnessRepositoryFile("a.bin", 3, List.of("abc"), true))).containsExactly("textConsistent");
		assertThat(violations(new HarnessRepositoryFile("a.txt", HarnessRepositoryFile.MAX_TEXT_BYTES + 1L,
			List.of("x"), false))).containsExactly("textConsistent");
		assertThat(violations(new HarnessRepositoryFile("a.txt", HarnessRepositoryFile.MAX_TEXT_BYTES + 1L,
			List.of(), false))).as("too large to show").isEmpty();
		assertThat(violations(new HarnessRepositoryFile("a.txt", 3, List.of(), false)))
			.as("a small text file is shown").containsExactly("textConsistent");
		assertThat(HarnessRepositoryFile.MAX_TEXT_BYTES).isEqualTo(1_000_000);
	}

	@Test
	void theWireCarriesExactlyTheseKeys() {
		assertThat(tree(MAPPER.writeValueAsString(general("portal"))).propertyNames()).containsExactlyInAnyOrder("id",
			"kind", "name", "forgeOrg", "recordName", "recordContext", "knowledgeBaseId", "publishMode", "cloneUrl",
			"defaultBranch", "empty", "updatedAt", "commitCount", "health", "gitSites");
		assertThat(tree(MAPPER.writeValueAsString(HarnessRepositoryListRequest.firstPage(HarnessRepositoryKind.GENERAL)))
			.propertyNames()).containsExactlyInAnyOrder("kind", "search", "first", "after");
		assertThat(tree(MAPPER.writeValueAsString(new HarnessRepositoryFileRequest(general("portal").id(), SHA,
			"index.html"))).propertyNames()).containsExactlyInAnyOrder("id", "sha", "path");
		assertThat(tree(MAPPER.writeValueAsString(HarnessRepositoryTree.without(T1,
			HarnessRepositoryReadState.NOT_FOUND))).propertyNames()).containsExactlyInAnyOrder("tenant", "state", "ref",
				"commit", "entries", "truncated");
		assertThat(tree(MAPPER.writeValueAsString(HarnessRepositoryRefusal.invalid("ref", "x"))).propertyNames())
			.containsExactlyInAnyOrder("code", "field", "message");
		assertThat(Optional.of(tree(MAPPER.writeValueAsString(new HarnessRepositoryFile("a", 1, List.of("a"), false))))
			.get().propertyNames()).containsExactlyInAnyOrder("path", "size", "text", "binary");
	}

	@Test
	void theRepositoriesPathsAreOneOperationWithNineSubPaths() {
		assertThat(HarnessPaths.REPOSITORIES).isEqualTo("repositories");
		List<String> subPaths = List.of(HarnessPaths.REPOSITORIES_SEGMENTS, HarnessPaths.REPOSITORIES_LIST,
			HarnessPaths.REPOSITORIES_TREE, HarnessPaths.REPOSITORIES_FILE, HarnessPaths.REPOSITORIES_BLOB,
			HarnessPaths.REPOSITORIES_CREATE, HarnessPaths.REPOSITORIES_UPDATE, HarnessPaths.REPOSITORIES_DELETE,
			HarnessPaths.REPOSITORIES_DEPLOY_GITSITE);
		assertThat(subPaths).containsExactly("segments", "list", "tree", "file", "blob", "create", "update", "delete",
			"deploy-gitsite").doesNotHaveDuplicates();
		assertThat(subPaths).allMatch(segment -> segment.matches("^[a-z]+(-[a-z]+)*$"));
		assertThat(List.of(HarnessPaths.TENANT_KNOWLEDGE_BASE_ROWS, HarnessPaths.ORGANIZATION_ADMINISTRATORS,
			HarnessPaths.PACKAGE_PROMOTION, HarnessPaths.TENANT_PROVISIONING, HarnessPaths.SAVE_FLOW,
			HarnessPaths.PACKAGE_ROLLOUT, HarnessPaths.PACKAGE_CHECK, HarnessPaths.PACKAGE_CONSUMERS))
			.doesNotContain(HarnessPaths.REPOSITORIES);
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.REPOSITORIES + "/" + T1 + "/" + HarnessPaths.REPOSITORIES_BLOB)
			.isEqualTo("/harness/repositories/U9000000000001/blob");
	}
}
