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
		new Sample(HarnessWireSamples.REPOSITORIES_DEPLOY_REFUSED, HarnessDeployGitSiteOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_SITES_FOUND, HarnessTenantSites.class),
		new Sample(HarnessWireSamples.REPOSITORIES_SITES_TENANT_ABSENT, HarnessTenantSites.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_REQUEST, HarnessCreateCustomAppRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_CHANGED, HarnessCreateCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_SITE_NAME_TAKEN, HarnessCreateCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_NO_ADMINISTRATOR, HarnessCreateCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_DOMAIN_TAKEN, HarnessCreateCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_INVALID_DOMAIN_PREFIX, HarnessCreateCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_INVALID_NAME, HarnessCreateCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_REQUEST, HarnessDeleteCustomAppRequest.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_CHANGED, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_REPOSITORY_KEPT, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_SITE_NOT_FOUND, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_REFERENCES, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_INVALID_SITE_ID, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_NO_ADMINISTRATOR, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_FORGE_UNAVAILABLE, HarnessDeleteCustomAppOutcome.class),
		new Sample(HarnessWireSamples.REPOSITORIES_DEPLOY_NO_ADMINISTRATOR, HarnessDeployGitSiteOutcome.class));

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
			.filteredOn(s -> s != HarnessWireSamples.REPOSITORIES_PAGE_NEWER && s != HarnessWireSamples.REPOSITORIES_SITES_NEWER).allMatch(covered::contains);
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
		assertThat(general.items().getFirst().gitSites()).extracting(HarnessGitSiteRef::id)
			.containsExactly("120062___3", "120062___6");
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
		assertThat(HarnessRepositoryRefusalCode.SITE_NAME_TAKEN.consoleCode()).contains("CONFLICT");
		assertThat(HarnessRepositoryRefusalCode.SITE_NAME_TAKEN.reason()).contains("name-taken");
		assertThat(HarnessRepositoryRefusalCode.DOMAIN_TAKEN.consoleCode()).contains("CONFLICT");
		assertThat(HarnessRepositoryRefusalCode.DOMAIN_TAKEN.reason()).contains("name-taken");
		assertThat(HarnessRepositoryRefusalCode.NO_TENANT_ADMINISTRATOR.consoleCode()).contains("PRECONDITION");
		assertThat(HarnessRepositoryRefusalCode.NO_TENANT_ADMINISTRATOR.reason()).contains("no-tenant-administrator");
		assertThat(HarnessRepositoryRefusalCode.SITE_NOT_FOUND.consoleCode()).contains("NOT_FOUND");
		assertThat(HarnessRepositoryRefusalCode.SITE_NOT_FOUND.reason()).contains("site-not-found");
		for (HarnessRepositoryRefusalCode code : HarnessRepositoryRefusalCode.values()) {
			if (code == HarnessRepositoryRefusalCode.UNKNOWN) {
				assertThat(code.consoleCode()).isEmpty();
				assertThat(code.reason()).isEmpty();
			}
			else {
				assertThat(code.consoleCode()).as(code.name()).get()
					.isIn("CONFLICT", "PRECONDITION", "UNAVAILABLE", "NOT_FOUND");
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
		for (HarnessRepositoryRefusalCode code : List.of(HarnessRepositoryRefusalCode.SITE_NAME_TAKEN,
				HarnessRepositoryRefusalCode.DOMAIN_TAKEN, HarnessRepositoryRefusalCode.NO_TENANT_ADMINISTRATOR)) {
			assertThat(violations(HarnessRepositoryRefusal.of(code, "x"))).as(code.name()).isEmpty();
			assertThat(violations(new HarnessRepositoryRefusal(code, List.of("name"), "x")))
				.as("%s: the gateway names Console's field from the code", code).containsExactly("fieldConsistentWithCode");
		}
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
				"GENERAL:" + "a".repeat(101), "GENERAL:U1:portal", "U1-general:portal", "GENERAL:a\\b", "GENERAL:-portal", "GENERAL:x.wiki", "GENERAL:x.rss",
				"GENERAL:x.atom")) {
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
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of("120062___3"),
			List.of("New"), "master", "index.html"))).as("one site, not two").containsExactly("oneSite");
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of(), List.of(), "master",
			"index.html"))).as("one site, not none").containsExactly("oneSite");
		assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of("U2.120062___3"), List.of(),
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
		String fourByte = "\uD83D\uDE00";
		assertThat(fourByte.getBytes(java.nio.charset.StandardCharsets.UTF_8)).as("UTF-8 never decodes to more chars"
			+ " than bytes").hasSizeGreaterThanOrEqualTo(fourByte.length());
		assertThat(HarnessRepositoryFile.MAX_TEXT_CHARS).isEqualTo(HarnessRepositoryFile.MAX_TEXT_BYTES);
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

	static HarnessRepository withBranchAndUrl(String branch, String cloneUrl) {
		return new HarnessRepository(HarnessRepositoryId.of(HarnessRepositoryKind.GENERAL, "portal"),
			HarnessRepositoryKind.GENERAL, List.of("portal"), "U1-general", List.of(), List.of(), List.of(), List.of(),
			List.of(cloneUrl), List.of(branch), List.of(false), List.of(), List.of(), HarnessRepositoryHealth.OK,
			List.of());
	}

	@Test
	void answersCarryWhatGitHoldsAndRequestsMayNotNameIt() {
		HarnessRepositoryTree tree = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_TREE_FOUND.json(),
			HarnessRepositoryTree.class);
		assertThat(tree.entries().getFirst().path()).isEqualTo("assets/Icon\r");
		assertThat(violations(tree)).as("a macOS Icon\\r lists").isEmpty();
		HarnessRepositoryId portal = HarnessRepositoryId.of(HarnessRepositoryKind.GENERAL, "portal");
		assertThat(violations(new HarnessRepositoryFileRequest(portal, SHA, "assets/Icon\r")))
			.as("but cannot be opened").containsExactly("path");
		for (String path : List.of("a\tb", "line\nbreak", "c1\u0085", "sep\u2028x", "Icon\r")) {
			HarnessRepositoryTreeEntry entry = new HarnessRepositoryTreeEntry(path, SHA);
			assertThat(violations(entry)).as(path).isEmpty();
			assertThat(MAPPER.readValue(MAPPER.writeValueAsString(entry), HarnessRepositoryTreeEntry.class))
				.isEqualTo(entry);
			assertThat(violations(new HarnessRepositoryFile(path, 1, List.of("x"), false))).as("a file answer echoes the"
				+ " strict request path: " + path).containsExactly("path");
		}
		assertThat(violations(new HarnessRepositoryTreeEntry("a\u0000b", SHA))).as("never a NUL").containsExactly("path");
		assertThat(violations(new HarnessRepositoryTreeEntry("", SHA))).containsExactly("path");
		for (String branch : List.of("fix#12", "m\u00e4in", "has space", "a..b")) {
			HarnessRepository row = withBranchAndUrl(branch, "https://demo.example.bluestep.net/git/general/portal.git");
			assertThat(violations(row)).as(branch).isEmpty();
			assertThat(MAPPER.readValue(MAPPER.writeValueAsString(row), HarnessRepository.class)).isEqualTo(row);
			HarnessRepositoryTree at = new HarnessRepositoryTree(T1, HarnessRepositoryReadState.FOUND, List.of(branch),
				List.of(SHA), List.of(), false);
			assertThat(violations(at)).as(branch).isEmpty();
			assertThat(violations(new HarnessRepositoryTreeRequest(portal, List.of(branch)))).as(branch)
				.containsExactly("ref[0].<list element>");
			assertThat(violations(new HarnessUpdateGeneralRepositoryRequest(HarnessRepositoryActor.superUser(USER),
				"portal", List.of(), List.of(branch)))).as(branch).containsExactly("defaultBranch[0].<list element>");
			assertThat(violations(new HarnessDeployGitSiteRequest(HarnessRepositoryActor.superUser(USER), "portal",
				List.of(), List.of("x"), branch, "index.html"))).as(branch).containsExactly("ref");
		}
		for (String control : List.of("a\tb", "a\nb", "a\rb", "a\u007fb", "a\u0000")) {
			assertThat(violations(withBranchAndUrl(control, "https://h.example/x.git"))).as("git refuses C0 in a ref")
				.containsExactly("defaultBranch[0].<list element>");
		}
		assertThat(violations(withBranchAndUrl("x".repeat(HarnessRepositoryRules.MAX_DISPLAY_REF_LENGTH + 1),
			"https://h.example/x.git"))).containsExactly("defaultBranch[0].<list element>");
	}

	@Test
	void aCloneUrlCarriesNoSecret() {
		for (String url : List.of("https://demo.example.bluestep.net/git/general/portal.git",
				"https://demo.example.bluestep.net:8443/git/530021___46479.git", "https://h.example",
				"https://h.example:1/x.git", "https://h.example:65535/x.git")) {
			assertThat(violations(withBranchAndUrl("master", url))).as(url).isEmpty();
			assertThat(HarnessRepositoryRules.isCloneUrl(url)).as(url).isTrue();
		}
		for (String url : List.of("https://user:TOKEN@demo.example.bluestep.net/git/general/portal.git",
				"https://TOKEN@demo.example.bluestep.net/git/x.git", "https://demo.example.bluestep.net/git/x.git?token=abc",
				"https://demo.example.bluestep.net/git/x.git#frag", "https://demo.example.bluestep.net/git/a@b.git",
				"http://demo.example.bluestep.net/git/x.git", "https://Demo.Example/x.git", "https://h.example:0/x",
				"https://h.example:123456/x", "https://h.example:65536/x", "https://h.example:99999/x",
				"https://h.example:01/x", "https:///x.git", "https://h.example/a b.git", "https://h.example/a\nb",
				"git@demo.example.bluestep.net:x.git", "https://h_x.example/x", "javascript:alert(1)")) {
			assertThat(violations(withBranchAndUrl("master", url))).as(url).containsExactly("cloneUrl[0].<list element>");
			assertThat(HarnessRepositoryRules.isCloneUrl(url)).as(url).isFalse();
		}
	}

	@Test
	void aSiteWithNoDomainListsAndTakesADeploy() {
		HarnessRepositoryPage general = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_PAGE_GENERAL.json(),
			HarnessRepositoryPage.class);
		HarnessGitSiteRef noDomain = general.items().getFirst().gitSites().getLast();
		assertThat(noDomain.host()).isEmpty();
		assertThat(violations(general)).isEmpty();
		HarnessDeployGitSiteRequest deploy = new HarnessDeployGitSiteRequest(HarnessRepositoryActor.superUser(USER),
			"portal", List.of(noDomain.id()), List.of(), "master", "index.html");
		assertThat(violations(deploy)).isEmpty();
		HarnessDeployGitSiteOutcome deployed = new HarnessDeployGitSiteOutcome(T1, HarnessRepositoryWriteState.CHANGED,
			List.of(noDomain), List.of());
		assertThat(violations(deployed)).isEmpty();
		String json = MAPPER.writeValueAsString(deployed);
		assertThat(tree(json).get("site").get(0).get("host").isEmpty()).isTrue();
		assertThat(MAPPER.readValue(json, HarnessDeployGitSiteOutcome.class)).isEqualTo(deployed);
		assertThat(violations(new HarnessGitSiteRef("120062___3", "x", List.of("a.example", "b.example"))))
			.containsExactly("host");
		assertThat(violations(new HarnessGitSiteRef("120062___3", "x", List.of("Bad_Host")))).containsExactly("host[0].<list element>");
	}

	@Test
	void listsAreCapped() {
		List<HarnessGitSiteRef> sites = java.util.stream.IntStream.range(0, HarnessRepository.MAX_GIT_SITES + 1)
			.mapToObj(i -> new HarnessGitSiteRef("120062___" + (i + 1), "s" + i, List.of())).toList();
		HarnessRepository many = new HarnessRepository(general("portal").id(), HarnessRepositoryKind.GENERAL,
			List.of("portal"), "U1-general", List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(),
			List.of(), List.of(), HarnessRepositoryHealth.OK, sites);
		assertThat(violations(many)).containsExactly("gitSites");
		List<HarnessRepositorySegment> segments = java.util.stream.IntStream.range(0, HarnessRepositorySegments.MAX_SEGMENTS + 1)
			.mapToObj(i -> new HarnessRepositorySegment(HarnessRepositoryKind.UNKNOWN, 0, 0)).toList();
		assertThat(violations(new HarnessRepositorySegments(T1, HarnessRepositoryReadState.UNKNOWN, segments)))
			.containsExactly("segments");
		assertThat(violations(new HarnessRepositoryFile("a", HarnessRepositoryFile.MAX_TEXT_BYTES,
			List.of("x".repeat(HarnessRepositoryFile.MAX_TEXT_CHARS + 1)), false))).containsExactly("text[0].<list element>");
		assertThat(HarnessRepositoryFileLookup.MAX_BLOB_BYTES).isEqualTo(10L * 1024 * 1024);
	}

	@Test
	void theSitesSamplesSayWhatTheyClaim() {
		HarnessTenantSites found = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_SITES_FOUND.json(),
			HarnessTenantSites.class);
		assertThat(found.state()).isEqualTo(HarnessRepositoryReadState.FOUND);
		assertThat(found.sites()).extracting(HarnessSiteRef::kind).containsExactly(HarnessSiteKind.GIT,
			HarnessSiteKind.WEB, HarnessSiteKind.ONE);
		assertThat(found.sites().getLast().host()).as("a site with no domain").isEmpty();
		HarnessTenantSites absent = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_SITES_TENANT_ABSENT.json(),
			HarnessTenantSites.class);
		assertThat(absent.sites()).isEmpty();
	}

	@Test
	void aNewerSiteKindBindsAsUnknownAndTheExtrasAreIgnored() {
		HarnessTenantSites newer = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_SITES_NEWER.json(),
			HarnessTenantSites.class);
		assertThat(newer.sites()).extracting(HarnessSiteRef::kind).containsExactly(HarnessSiteKind.UNKNOWN);
		assertThat(violations(newer)).isEmpty();
		assertThat(MAPPER.readValue("\"git\"", HarnessSiteKind.class)).as("exact names only").isEqualTo(HarnessSiteKind.UNKNOWN);
		assertThat(MAPPER.readValue("\"GIT\"", HarnessSiteKind.class)).isEqualTo(HarnessSiteKind.GIT);
	}

	@Test
	void aSiteRefIsHeldToTheSiteRules() {
		assertThat(violations(new HarnessSiteRef("120062___3", "x", List.of("a.example"), HarnessSiteKind.GIT))).isEmpty();
		assertThat(violations(new HarnessSiteRef("0120062___3", "x", List.of(), HarnessSiteKind.WEB))).containsExactly("id");
		assertThat(violations(new HarnessSiteRef("portal", "x", List.of(), HarnessSiteKind.WEB))).containsExactly("id");
		assertThat(violations(new HarnessSiteRef("120062___3", "x", List.of("a.example", "b.example"), HarnessSiteKind.ONE)))
			.containsExactly("host");
		assertThat(violations(new HarnessSiteRef("120062___3", "x", List.of("Bad_Host"), HarnessSiteKind.ONE)))
			.containsExactly("host[0].<list element>");
		assertThat(violations(new HarnessSiteRef("120062___3", " ", List.of(), HarnessSiteKind.ONE))).containsExactly("name");
		HarnessSiteRef site = new HarnessSiteRef("120062___3", "x", List.of(), HarnessSiteKind.GIT);
		assertThat(violations(new HarnessTenantSites(T1, HarnessRepositoryReadState.TENANT_ABSENT, List.of(site))))
			.containsExactly("contentConsistentWithState");
		assertThat(violations(HarnessTenantSites.without(T1, HarnessRepositoryReadState.FOUND))).isEmpty();
		List<HarnessSiteRef> many = java.util.stream.IntStream.range(0, HarnessTenantSites.MAX_SITES + 1)
			.mapToObj(i -> new HarnessSiteRef("120062___" + (i + 1), "s", List.of(), HarnessSiteKind.WEB)).toList();
		assertThat(violations(new HarnessTenantSites(T1, HarnessRepositoryReadState.FOUND, many))).containsExactly("sites");
	}

	static HarnessGitSiteRef newSite() {
		return new HarnessGitSiteRef("120062___7", "Volunteer signup", List.of("volunteers.demo.example.com"));
	}

	@Test
	void theCreateCustomAppSamplesSayWhatTheyClaim() {
		HarnessCreateCustomAppRequest request = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_REQUEST.json(), HarnessCreateCustomAppRequest.class);
		assertThat(request.actor().role()).isEqualTo(HarnessRepositoryActorRole.SUPER);
		assertThat(request.host()).containsExactly("volunteers.demo.example.com");
		HarnessCreateCustomAppOutcome changed = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_CHANGED.json(), HarnessCreateCustomAppOutcome.class);
		assertThat(changed.repository().getFirst().commitCount()).as("the seed commit").containsExactly(1L);
		assertThat(changed.repository().getFirst().empty()).containsExactly(false);
		assertThat(changed.repository().getFirst().gitSites()).containsExactlyElementsOf(changed.site());
		assertThat(MAPPER.readValue(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_SITE_NAME_TAKEN.json(),
			HarnessCreateCustomAppOutcome.class).refusal().getFirst().code())
			.isEqualTo(HarnessRepositoryRefusalCode.SITE_NAME_TAKEN);
		assertThat(MAPPER.readValue(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_NO_ADMINISTRATOR.json(),
			HarnessCreateCustomAppOutcome.class).refusal().getFirst().code())
			.isEqualTo(HarnessRepositoryRefusalCode.NO_TENANT_ADMINISTRATOR);
		HarnessRepositoryRefusal domain = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_DOMAIN_TAKEN
			.json(), HarnessCreateCustomAppOutcome.class).refusal().getFirst();
		assertThat(domain.code()).isEqualTo(HarnessRepositoryRefusalCode.DOMAIN_TAKEN);
		assertThat(domain.field()).as("Console's field comes from the code").isEmpty();
		HarnessRepositoryRefusal prefix = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_INVALID_DOMAIN_PREFIX.json(),
			HarnessCreateCustomAppOutcome.class).refusal().getFirst();
		assertThat(prefix.code()).isEqualTo(HarnessRepositoryRefusalCode.INVALID_REQUEST);
		assertThat(prefix.field()).as("host travels as Console's domainPrefix").containsExactly("domainPrefix");
		HarnessRepositoryRefusal name = MAPPER.readValue(HarnessWireSamples.REPOSITORIES_CREATE_CUSTOM_APP_INVALID_NAME
			.json(), HarnessCreateCustomAppOutcome.class).refusal().getFirst();
		assertThat(name.code()).isEqualTo(HarnessRepositoryRefusalCode.INVALID_REQUEST);
		assertThat(name.field()).as("siteName travels as Console's name").containsExactly("name");
		HarnessDeployGitSiteOutcome deploy = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DEPLOY_NO_ADMINISTRATOR.json(), HarnessDeployGitSiteOutcome.class);
		assertThat(deploy.state()).isEqualTo(HarnessRepositoryWriteState.REFUSED);
		assertThat(deploy.refusal().getFirst().code()).isEqualTo(HarnessRepositoryRefusalCode.NO_TENANT_ADMINISTRATOR);
	}

	@Test
	void anUnknownCodeNameBindsAsUnknown() {
		String newer = HarnessWireSamples.REPOSITORIES_DEPLOY_NO_ADMINISTRATOR.json()
			.replace("NO_TENANT_ADMINISTRATOR", "SOMETHING_LATER");
		HarnessDeployGitSiteOutcome bound = MAPPER.readValue(newer, HarnessDeployGitSiteOutcome.class);
		assertThat(bound.refusal().getFirst().code()).isEqualTo(HarnessRepositoryRefusalCode.UNKNOWN);
		assertThat(violations(bound)).isEmpty();
	}

	@Test
	void aCreateCustomAppAnswerAgreesWithItsState() {
		HarnessRepository made = general("volunteer-signup");
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, List.of(made),
			List.of(newSite()), List.of()))).isEmpty();
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, List.of(made),
			List.of(), List.of()))).as("a create names its site").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, List.of(),
			List.of(newSite()), List.of()))).as("and its repository").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED,
			List.of(missingScript()), List.of(newSite()), List.of()))).as("a general repository")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.UNCHANGED,
			List.of(made), List.of(newSite()), List.of()))).as("not idempotent: never UNCHANGED")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.NOT_FOUND, List.of(),
			List.of(), List.of()))).as("names nothing that could be missing").containsExactly("contentConsistentWithState");
		assertThat(violations(HarnessCreateCustomAppOutcome.refused(T1, HarnessRepositoryRefusal.of(
			HarnessRepositoryRefusalCode.DOMAIN_TAKEN, "A site already answers on that host.")))).isEmpty();
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.REFUSED, List.of(made),
			List.of(), List.of(HarnessRepositoryRefusal.of(HarnessRepositoryRefusalCode.FORGE_UNAVAILABLE, "x")))))
			.as("a refusal carries nothing else").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.TENANT_ABSENT,
			List.of(), List.of(), List.of()))).isEmpty();
		assertThat(violations(new HarnessCreateCustomAppOutcome(T1, HarnessRepositoryWriteState.UNKNOWN, List.of(made),
			List.of(), List.of()))).as("UNKNOWN is held to nothing").isEmpty();
	}

	@Test
	void aCreateCustomAppRequestIsHeldToTheSharedRules() {
		HarnessRepositoryActor actor = HarnessRepositoryActor.resellerUser(USER, RESELLER);
		assertThat(violations(new HarnessCreateCustomAppRequest(actor, "Volunteer signup", "volunteer-signup",
			"index.html", "master", List.of()))).as("no host: a site with no domain").isEmpty();
		assertThat(violations(new HarnessCreateCustomAppRequest(actor, "Volunteer signup", "volunteer-signup",
			"web/index.html", "release/2026.12", List.of("volunteers.demo.example.com")))).isEmpty();
		assertThat(violations(new HarnessCreateCustomAppRequest(actor, " padded", "Volunteer", "/index.html",
			"main.lock", List.of("Volunteers.Example.com")))).containsExactly("branch", "host[0].<list element>",
				"indexPath", "repositoryName", "siteName");
		for (String branch : List.of("a//b", "main/", "main.", "feature/.x", "x.lock/y", "a..b", "-x", "a@{1}", "HEAD",
				"1f2e3d4c5b6a79881726354a5b6c7d8e9f001122", "1F2E3D4C5B6A79881726354A5B6C7D8E9F001122", "refs/heads/main",
				"refs/x")) {
			assertThat(violations(new HarnessCreateCustomAppRequest(actor, "a", "a", "index.html", branch, List.of())))
				.as(branch).containsExactly("branch");
		}
		for (String host : List.of("volunteers", "volunteers.", "*.demo.example.com", "https://v.example.com",
				"v.example.com:443", "-v.example.com", "v_x.example.com", "v.example.com/x", "v..example.com", "")) {
			assertThat(violations(new HarnessCreateCustomAppRequest(actor, "a", "a", "index.html", "master",
				List.of(host)))).as(host).containsExactly("host[0].<list element>");
		}
		assertThat(violations(new HarnessCreateCustomAppRequest(actor, "a", "a", "index.html", "master",
			List.of("a.example.com", "b.example.com")))).containsExactly("host");
		assertThat(violations(new HarnessCreateCustomAppRequest(new HarnessRepositoryActor(USER,
			HarnessRepositoryActorRole.SUPER, List.of(RESELLER)), "a", "a", "index.html", "master", List.of())))
			.containsExactly("actor.roleConsistent");
		assertThat(tree(MAPPER.writeValueAsString(new HarnessCreateCustomAppRequest(actor, "a", "a", "index.html",
			"master", List.of()))).propertyNames()).containsExactlyInAnyOrder("actor", "siteName", "repositoryName",
				"indexPath", "branch", "host");
		assertThat(tree(MAPPER.writeValueAsString(HarnessCreateCustomAppOutcome.refused(T1, HarnessRepositoryRefusal.of(
			HarnessRepositoryRefusalCode.NAME_TAKEN, "x")))).propertyNames()).containsExactlyInAnyOrder("tenant",
				"state", "repository", "site", "refusal");
	}

	@Test
	void aWriteSetsOrDeploysOnlyABranchGitAccepts() {
		HarnessRepositoryActor actor = HarnessRepositoryActor.superUser(USER);
		for (String ref : List.of("main/", "feature/.x", "x.lock", "a//b", "v2.")) {
			assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of(), List.of("New"), ref,
				"index.html"))).as(ref).containsExactly("ref");
			assertThat(violations(new HarnessUpdateGeneralRepositoryRequest(actor, "portal", List.of(), List.of(ref))))
				.as(ref).containsExactly("defaultBranch[0].<list element>");
			assertThat(violations(new HarnessRepositoryTreeRequest(HarnessRepositoryId.of(HarnessRepositoryKind.GENERAL,
				"portal"), List.of(ref)))).as("a read still takes %s", ref).isEmpty();
		}
		for (String ref : List.of(SHA, "HEAD", "refs/heads/main", "refs/tags/v2.1")) {
			assertThat(violations(new HarnessDeployGitSiteRequest(actor, "portal", List.of(), List.of("New"), ref,
				"index.html"))).as("a deploy still names %s", ref).isEmpty();
		}
	}

	@Test
	void theDeleteCustomAppSamplesSayWhatTheyClaim() {
		HarnessDeleteCustomAppRequest request = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_REQUEST.json(), HarnessDeleteCustomAppRequest.class);
		assertThat(request.actor().role()).isEqualTo(HarnessRepositoryActorRole.SUPER);
		assertThat(request.siteId()).isEqualTo(newSite().id());
		HarnessDeleteCustomAppOutcome changed = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_CHANGED.json(), HarnessDeleteCustomAppOutcome.class);
		assertThat(changed.state()).isEqualTo(HarnessRepositoryWriteState.CHANGED);
		assertThat(changed.siteId()).containsExactly(newSite().id());
		assertThat(changed.removedHosts()).containsExactlyElementsOf(newSite().host());
		assertThat(changed.repositoryName()).containsExactly("volunteer-signup");
		assertThat(changed.repositoryDeleted()).isTrue();
		HarnessDeleteCustomAppOutcome kept = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_REPOSITORY_KEPT.json(), HarnessDeleteCustomAppOutcome.class);
		assertThat(kept.state()).as("the site is gone, so the call succeeded").isEqualTo(HarnessRepositoryWriteState.CHANGED);
		assertThat(kept.repositoryName()).containsExactly("volunteer-signup");
		assertThat(kept.repositoryDeleted()).isFalse();
		assertThat(MAPPER.readValue(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_SITE_NOT_FOUND.json(),
			HarnessDeleteCustomAppOutcome.class).refusal().getFirst().code())
			.isEqualTo(HarnessRepositoryRefusalCode.SITE_NOT_FOUND);
		assertThat(MAPPER.readValue(HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_REFERENCES.json(),
			HarnessDeleteCustomAppOutcome.class).refusal().getFirst().code())
			.isEqualTo(HarnessRepositoryRefusalCode.GITSITE_REFERENCES);
		HarnessRepositoryRefusal invalid = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_INVALID_SITE_ID.json(),
			HarnessDeleteCustomAppOutcome.class).refusal().getFirst();
		assertThat(invalid.code()).isEqualTo(HarnessRepositoryRefusalCode.INVALID_REQUEST);
		assertThat(invalid.field()).containsExactly("siteId");
		HarnessDeleteCustomAppOutcome noAdmin = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_NO_ADMINISTRATOR.json(), HarnessDeleteCustomAppOutcome.class);
		assertThat(noAdmin.refusal().getFirst().code()).isEqualTo(HarnessRepositoryRefusalCode.NO_TENANT_ADMINISTRATOR);
		HarnessDeleteCustomAppOutcome forge = MAPPER.readValue(
			HarnessWireSamples.REPOSITORIES_DELETE_CUSTOM_APP_FORGE_UNAVAILABLE.json(), HarnessDeleteCustomAppOutcome.class);
		assertThat(forge.state()).isEqualTo(HarnessRepositoryWriteState.REFUSED);
		assertThat(forge.refusal().getFirst().code()).isEqualTo(HarnessRepositoryRefusalCode.FORGE_UNAVAILABLE);
		assertThat(forge.siteId()).as("nothing was deleted").isEmpty();
	}

	@Test
	void aDeleteCustomAppAnswerAgreesWithItsState() {
		List<String> id = List.of("120062___7");
		List<String> hosts = List.of("volunteers.demo.example.com");
		List<String> name = List.of("volunteer-signup");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, hosts, name,
			true, List.of()))).isEmpty();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, hosts, name,
			false, List.of()))).as("the repository is left").isEmpty();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, List.of(),
			List.of(), false, List.of()))).as("no domain and no general repository").isEmpty();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, List.of(), hosts,
			name, true, List.of()))).as("a delete names its site").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, hosts,
			List.of(), true, List.of()))).as("a repository deleted is a repository named")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, hosts, name,
			true, List.of(HarnessRepositoryRefusal.of(HarnessRepositoryRefusalCode.FORGE_UNAVAILABLE, "x")))))
			.as("a change carries no refusal").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.UNCHANGED, id, hosts, name,
			true, List.of()))).as("not idempotent: never UNCHANGED").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.NOT_FOUND, List.of(),
			List.of(), List.of(), false, List.of()))).as("an unknown site is a refusal")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(HarnessDeleteCustomAppOutcome.refused(T1, HarnessRepositoryRefusal.of(
			HarnessRepositoryRefusalCode.GITSITE_REFERENCES, "x")))).isEmpty();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.REFUSED, id, List.of(),
			List.of(), false, List.of(HarnessRepositoryRefusal.of(HarnessRepositoryRefusalCode.SITE_NOT_FOUND, "x")))))
			.as("a refusal deleted nothing").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.TENANT_ABSENT,
			List.of(), List.of(), List.of(), false, List.of()))).isEmpty();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.UNKNOWN, id, hosts, name,
			false, List.of()))).as("UNKNOWN is held to nothing").isEmpty();
	}

	@Test
	void aDeleteCustomAppAnswerCarriesNothingItsStateDoesNotAllow() {
		HarnessRepositoryRefusal refusal = HarnessRepositoryRefusal.of(HarnessRepositoryRefusalCode.SITE_NOT_FOUND, "x");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.REFUSED, List.of(),
			List.of("volunteers.demo.example.com"), List.of(), false, List.of(refusal))))
			.as("a refusal released no host").containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.REFUSED, List.of(),
			List.of(), List.of(), true, List.of(refusal)))).as("nor deleted a repository")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.TENANT_ABSENT, List.of(),
			List.of(), List.of(), false, List.of(refusal)))).as("an absent tenant carries no refusal")
			.containsExactly("contentConsistentWithState");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED,
			List.of("120062___7", "120062___8"), List.of(), List.of(), false, List.of())))
			.as("one site is deleted").containsExactly("contentConsistentWithState", "siteId");
	}

	@Test
	void theRemovedHostsAreFewAndDistinct() {
		List<String> id = List.of("120062___7");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id,
			List.of("a.example.com", "a.example.com"), List.of(), false, List.of()))).containsExactly("removedHostsDistinct");
		List<String> hundred = java.util.stream.IntStream.range(0, 100).mapToObj(i -> "h" + i + ".example.com").toList();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, hundred,
			List.of(), false, List.of()))).isEmpty();
		List<String> many = java.util.stream.IntStream.range(0, 101).mapToObj(i -> "h" + i + ".example.com").toList();
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED, id, many,
			List.of(), false, List.of()))).containsExactly("removedHosts");
	}

	@Test
	void aDeleteCustomAppRequestIsHeldToTheSharedRules() {
		HarnessRepositoryActor actor = HarnessRepositoryActor.resellerUser(USER, RESELLER);
		assertThat(violations(new HarnessDeleteCustomAppRequest(actor, "120062___7"))).isEmpty();
		for (String siteId : List.of("", "120062", "120062___", "___7", "0___7", "120062___0", "a___7", "120062___7 ",
				"120062__7", "1234567890___7")) {
			assertThat(violations(new HarnessDeleteCustomAppRequest(actor, siteId))).as(siteId).containsExactly("siteId");
		}
		assertThat(violations(new HarnessDeleteCustomAppRequest(new HarnessRepositoryActor(USER,
			HarnessRepositoryActorRole.SUPER, List.of(RESELLER)), "120062___7"))).containsExactly("actor.roleConsistent");
		assertThat(tree(MAPPER.writeValueAsString(new HarnessDeleteCustomAppRequest(actor, "120062___7")))
			.propertyNames()).containsExactlyInAnyOrder("actor", "siteId");
		assertThat(tree(MAPPER.writeValueAsString(HarnessDeleteCustomAppOutcome.refused(T1, HarnessRepositoryRefusal.of(
			HarnessRepositoryRefusalCode.SITE_NOT_FOUND, "x")))).propertyNames()).containsExactlyInAnyOrder("tenant",
				"state", "siteId", "removedHosts", "repositoryName", "repositoryDeleted", "refusal");
		assertThat(violations(new HarnessDeleteCustomAppOutcome(T1, HarnessRepositoryWriteState.CHANGED,
			List.of("120062___7"), List.of("Bad_Host"), List.of("Bad Name"), false, List.of())))
			.containsExactly("removedHosts[0].<list element>", "repositoryName[0].<list element>");
	}

	@Test
	void theDeleteCustomAppPathIsTheTwelfthSubPath() {
		assertThat(HarnessPaths.REPOSITORIES_DELETE_CUSTOM_APP).isEqualTo("delete-custom-app");
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.REPOSITORIES + "/" + T1 + "/"
			+ HarnessPaths.REPOSITORIES_DELETE_CUSTOM_APP).isEqualTo("/harness/repositories/U9000000000001/delete-custom-app");
		assertThat(List.of(HarnessPaths.REPOSITORIES_SEGMENTS, HarnessPaths.REPOSITORIES_LIST,
			HarnessPaths.REPOSITORIES_TREE, HarnessPaths.REPOSITORIES_FILE, HarnessPaths.REPOSITORIES_BLOB,
			HarnessPaths.REPOSITORIES_CREATE, HarnessPaths.REPOSITORIES_UPDATE, HarnessPaths.REPOSITORIES_DELETE,
			HarnessPaths.REPOSITORIES_DEPLOY_GITSITE, HarnessPaths.REPOSITORIES_SITES,
			HarnessPaths.REPOSITORIES_CREATE_CUSTOM_APP, HarnessPaths.REPOSITORIES_DELETE_CUSTOM_APP))
			.doesNotHaveDuplicates().allMatch(segment -> segment.matches("^[a-z]+(-[a-z]+)*$"));
	}

	@Test
	void theCreateCustomAppPathIsTheEleventhSubPath() {
		assertThat(HarnessPaths.REPOSITORIES_CREATE_CUSTOM_APP).isEqualTo("create-custom-app");
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.REPOSITORIES + "/" + T1 + "/"
			+ HarnessPaths.REPOSITORIES_CREATE_CUSTOM_APP).isEqualTo("/harness/repositories/U9000000000001/create-custom-app");
		assertThat(List.of(HarnessPaths.REPOSITORIES_SEGMENTS, HarnessPaths.REPOSITORIES_LIST,
			HarnessPaths.REPOSITORIES_TREE, HarnessPaths.REPOSITORIES_FILE, HarnessPaths.REPOSITORIES_BLOB,
			HarnessPaths.REPOSITORIES_CREATE, HarnessPaths.REPOSITORIES_UPDATE, HarnessPaths.REPOSITORIES_DELETE,
			HarnessPaths.REPOSITORIES_DEPLOY_GITSITE, HarnessPaths.REPOSITORIES_SITES,
			HarnessPaths.REPOSITORIES_CREATE_CUSTOM_APP)).doesNotHaveDuplicates()
			.allMatch(segment -> segment.matches("^[a-z]+(-[a-z]+)*$"));
	}

	@Test
	void theSitesPathIsTheTenthSubPath() {
		assertThat(HarnessPaths.REPOSITORIES_SITES).isEqualTo("sites");
		assertThat(HarnessPaths.STABLE_PREFIX + HarnessPaths.REPOSITORIES + "/" + T1 + "/" + HarnessPaths.REPOSITORIES_SITES)
			.isEqualTo("/harness/repositories/U9000000000001/sites");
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
