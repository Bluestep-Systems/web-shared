package dev.bluestep.harness.relay;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import dev.bluestep.harness.dto.repositories.HarnessRepositoryActorRole;
import dev.bluestep.harness.dto.tenantrelay.HarnessRelayDocumentRef;
import graphql.language.Definition;
import graphql.language.Document;
import graphql.language.Field;
import graphql.language.FragmentSpread;
import graphql.language.ListType;
import graphql.language.Node;
import graphql.language.NonNullType;
import graphql.language.OperationDefinition;
import graphql.language.Selection;
import graphql.language.TypeName;
import graphql.language.VariableDefinition;
import graphql.language.VariableReference;
import graphql.parser.InvalidSyntaxException;
import graphql.parser.Parser;

/**
 * The tenant relay's allow-list holds: every document the registry ships is complete, classified, pinned, and one
 * operation of the type its kind says; a write is one mutation field, which takes {@code $expectedVersion: Int!} unless
 * it creates; and no
 * GraphQL text lives anywhere in this module but the registry. A change that fails here is a change to what Console
 * may run on a tenant: it needs the security review {@code README.md} requires, not a looser test.
 */
@SuppressWarnings("removal") // the registry, deprecated by 1.12.0, stays published until Console stops calling the relay
class HarnessRelayRegistryGuardTest {

	/**
	 * Every document's hash, pinned a second time beside the manifest's, so a text change is deliberate twice over. A
	 * document added is a line here.
	 */
	static final Map<String, String> PINNED = Map.of(
		"capabilities", "ba4336a1d3eb5a13fbae33f217246daaa053ff8e163acfc69d0d0bb34873a77a",
		"change-history", "7fa845a1a5834c43b4d58ec65181f7e0849f64c37df2f9221ec0181e4d39b363");

	static final Path MAIN = Path.of("src/main");

	static final Path RELAY = MAIN.resolve("resources/relay");

	static final String CAPABILITIES = "query Capabilities {\n  adminScope {\n    organizationAdmin\n  }\n}\n";

	// ---- the shipped registry

	@Test
	void theShippedRegistryLoadsWithEveryDocumentPinned() {
		HarnessRelayRegistry registry = HarnessRelayRegistry.shipped();
		Map<String, String> hashes = new HashMap<>();
		registry.documents().forEach(document -> hashes.put(document.id(), document.sha256()));
		assertThat(hashes).isEqualTo(PINNED);
		assertThat(registry.documents()).extracting(HarnessRelayDocument::id).containsExactly("capabilities",
			"change-history");
	}

	@Test
	void everyDocumentIsCompletelyClassified() {
		String version = artifactVersion();
		for (HarnessRelayDocument document : HarnessRelayRegistry.shipped().documents()) {
			assertThat(document.description()).as(document.id()).isNotBlank();
			assertThat(document.tiers()).as(document.id()).isNotEmpty()
				.isSubsetOf(HarnessRepositoryActorRole.SUPER, HarnessRepositoryActorRole.RESELLER);
			assertThat(document.stepUp() == HarnessRelayStepUp.NONE).as(document.id())
				.isEqualTo(document.kind() == HarnessRelayKind.READ);
			assertThat(compareVersions(document.since(), version)).as(document.id() + " since " + document.since()
				+ " is not after this artifact's version " + version).isLessThanOrEqualTo(0);
			assertThat(document.ref().sha256()).isEqualTo(HarnessRelayRegistry.sha256(
				document.text().getBytes(StandardCharsets.UTF_8)));
		}
	}

	@Test
	void theFirstDocumentsAreReadsForBothTiers() {
		for (HarnessRelayDocument document : HarnessRelayRegistry.shipped().documents()) {
			assertThat(document.kind()).as(document.id()).isEqualTo(HarnessRelayKind.READ);
			assertThat(document.stepUp()).as(document.id()).isEqualTo(HarnessRelayStepUp.NONE);
			assertThat(document.admits(HarnessRepositoryActorRole.SUPER)).as(document.id()).isTrue();
			assertThat(document.admits(HarnessRepositoryActorRole.RESELLER)).as(document.id()).isTrue();
			assertThat(document.admits(HarnessRepositoryActorRole.UNKNOWN)).as(document.id()).isFalse();
		}
		assertThat(HarnessRelayRegistry.shipped().byId("capabilities").orElseThrow().area()).isEqualTo("tenant");
		assertThat(HarnessRelayRegistry.shipped().byId("change-history").orElseThrow().area()).isEqualTo("audit");
	}

	@Test
	void everyDocumentIsOneOperationOfItsKind() {
		for (HarnessRelayDocument document : HarnessRelayRegistry.shipped().documents()) {
			assertThat(problems(document.id(), document.kind(), document.text())).as(document.id()).isEmpty();
		}
	}

	@Test
	void aCallResolvesOnlyByIdAndExactHash() {
		HarnessRelayRegistry registry = HarnessRelayRegistry.shipped();
		HarnessRelayDocument capabilities = registry.byId("capabilities").orElseThrow();
		assertThat(registry.resolve(capabilities.ref())).contains(capabilities);
		assertThat(registry.resolve(new HarnessRelayDocumentRef("capabilities", PINNED.get("change-history"))))
			.isEmpty();
		assertThat(registry.resolve(new HarnessRelayDocumentRef("capabilities", "0".repeat(64)))).isEmpty();
		assertThat(registry.resolve(new HarnessRelayDocumentRef("no-such-document", PINNED.get("capabilities"))))
			.isEmpty();
		assertThat(registry.byId("no-such-document")).isEmpty();
	}

	// ---- no document text outside the registry

	@Test
	void everyFileUnderRelayIsListedAndNoGraphQlLivesElsewhere() throws IOException {
		List<String> listed = HarnessRelayRegistry.shipped().documents().stream().map(HarnessRelayDocument::resource)
			.toList();
		try (Stream<Path> files = Files.walk(RELAY)) {
			List<String> found = files.filter(Files::isRegularFile)
				.map(path -> "relay/" + RELAY.relativize(path).toString().replace('\\', '/')).toList();
			assertThat(found).as("every file under relay/ is the manifest or a listed document")
				.containsExactlyInAnyOrderElementsOf(Stream.concat(listed.stream(),
					Stream.of(HarnessRelayRegistry.MANIFEST)).toList());
		}
		try (Stream<Path> files = Files.walk(MAIN)) {
			assertThat(files.filter(Files::isRegularFile).filter(path -> !path.startsWith(RELAY))
				.map(Path::toString).filter(name -> name.endsWith(".graphql") || name.endsWith(".graphqls")
					|| name.endsWith(".gql")))
				.as("GraphQL files outside the registry").isEmpty();
		}
	}

	@Test
	void noJavaSourceCarriesAnOperation() throws IOException {
		List<String> offenders = new ArrayList<>();
		try (Stream<Path> files = Files.walk(MAIN.resolve("java"))) {
			for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
				for (String literal : stringLiterals(Files.readString(file))) {
					if (isExecutable(literal)) {
						offenders.add(file + ": " + literal);
					}
				}
			}
		}
		assertThat(offenders).isEmpty();
	}

	@Test
	void noResourceOutsideRelayIsAnOperation() throws IOException {
		List<String> offenders = new ArrayList<>();
		try (Stream<Path> files = Files.walk(MAIN.resolve("resources"))) {
			for (Path file : files.filter(Files::isRegularFile).filter(path -> !path.startsWith(RELAY)).toList()) {
				if (isExecutable(new String(Files.readAllBytes(file), StandardCharsets.UTF_8))) {
					offenders.add(file.toString());
				}
			}
		}
		assertThat(offenders).isEmpty();
	}

	@Test
	void theOffRegistryScanBites() {
		assertThat(isExecutable("{ adminScope { organizationAdmin } }")).isTrue();
		assertThat(isExecutable("query # a comment\n Named($id: TopId!) { history(id: $id) { totalCount } }")).isTrue();
		assertThat(isExecutable("query ($id: TopId!) { history(id: $id) { totalCount } }")).isTrue();
		assertThat(isExecutable("mutation { logout }")).isTrue();
		assertThat(isExecutable("{\"json\": 1}")).isFalse();
		assertThat(isExecutable("a {@code query} in prose")).isFalse();
		assertThat(stringLiterals("String a = \"{ a }\"; String b = \"\"\"\n  query Q { b }\n  \"\"\"; char c = '\"';"))
			.containsExactly("{ a }", "  query Q { b }\n  ");
	}

	// ---- the rules the guard applies, shown to bite

	@Test
	void theGuardRefusesWhatItShould() {
		assertThat(problems("capabilities", HarnessRelayKind.READ, CAPABILITIES)).isEmpty();
		assertThat(problems("capabilities", HarnessRelayKind.READ, "{ adminScope { organizationAdmin } }"))
			.anyMatch(problem -> problem.contains("named Capabilities"));
		assertThat(problems("capabilities", HarnessRelayKind.READ, "query Other { adminScope { organizationAdmin } }"))
			.anyMatch(problem -> problem.contains("named Capabilities"));
		assertThat(problems("capabilities", HarnessRelayKind.READ,
			CAPABILITIES + "query Second { adminScope { organizationAdmin } }"))
			.anyMatch(problem -> problem.contains("exactly one"));
		assertThat(problems("capabilities", HarnessRelayKind.READ,
			"query Capabilities { ...F }\nfragment F on Query { adminScope { organizationAdmin } }\n"))
			.anyMatch(problem -> problem.contains("exactly one"));
		assertThat(problems("capabilities", HarnessRelayKind.WRITE, CAPABILITIES))
			.anyMatch(problem -> problem.contains("mutation"));
		assertThat(problems("capabilities", HarnessRelayKind.READ, "mutation Capabilities { logout }"))
			.anyMatch(problem -> problem.contains("query"));
		assertThat(problems("capabilities", HarnessRelayKind.READ, "subscription Capabilities { ticks }"))
			.anyMatch(problem -> problem.contains("query"));
		assertThat(problems("capabilities", HarnessRelayKind.READ, "query Capabilities { __schema { types { name } } }"))
			.anyMatch(problem -> problem.contains("introspection"));
		assertThat(problems("capabilities", HarnessRelayKind.READ,
			"query Capabilities { adminScope { organizationAdmin } x: __type(name: \"User\") { name } }"))
			.anyMatch(problem -> problem.contains("introspection"));
		assertThat(problems("capabilities", HarnessRelayKind.READ, "query Capabilities { adminScope {"))
			.anyMatch(problem -> problem.contains("does not parse"));
		assertThat(problems("capabilities", HarnessRelayKind.READ,
			"query Capabilities { history(id: \"1\") { totalCount } __typename }")).isEmpty();
	}

	@Test
	void aWriteThatUpdatesMustTakeExpectedVersion() {
		String update = "mutation RenameForm($id: TopId!, $label: String!, $expectedVersion: Int!) {\n"
			+ "  updateRelateForm(inputs: [{id: $id, label: $label, expectedVersion: $expectedVersion}]) { id }\n}\n";
		assertThat(problems("rename-form", HarnessRelayKind.WRITE, update)).isEmpty();
		assertThat(problems("rename-form", HarnessRelayKind.WRITE,
			"mutation RenameForm($id: TopId!, $label: String!) {\n"
				+ "  updateRelateForm(inputs: [{id: $id, label: $label}]) { id }\n}\n"))
			.anyMatch(problem -> problem.contains("$expectedVersion: Int!"));
		assertThat(problems("rename-form", HarnessRelayKind.WRITE,
			"mutation RenameForm($id: TopId!, $expectedVersion: Int) {\n"
				+ "  updateRelateForm(inputs: [{id: $id, expectedVersion: $expectedVersion}]) { id }\n}\n"))
			.as("nullable is not enough").anyMatch(problem -> problem.contains("$expectedVersion: Int!"));
		assertThat(problems("rename-form", HarnessRelayKind.WRITE,
			"mutation RenameForm($id: TopId!, $expectedVersion: Int!) {\n"
				+ "  updateRelateForm(inputs: [{id: $id}]) { id }\n}\n"))
			.as("declared but never sent").anyMatch(problem -> problem.contains("passes"));
		assertThat(problems("delete-form", HarnessRelayKind.WRITE,
			"mutation DeleteForm($id: TopId!) { deleteRemoteObject(ids: [$id]) }"))
			.as("a delete is not a create").anyMatch(problem -> problem.contains("$expectedVersion: Int!"));
		assertThat(problems("create-folder", HarnessRelayKind.WRITE,
			"mutation CreateFolder($name: String!) { createRelateFolder(inputs: [{name: $name}]) { id } }"))
			.as("a create has no version to be stale against").isEmpty();
		assertThat(problems("create-folder", HarnessRelayKind.WRITE,
			"mutation CreateFolder($name: String!, $id: TopId!) {\n"
				+ "  createRelateFolder(inputs: [{name: $name}]) { id }\n  deleteRemoteObject(ids: [$id])\n}\n"))
			.as("a create beside a delete").anyMatch(problem -> problem.contains("exactly one top-level mutation field"));
		assertThat(problems("delete-forms", HarnessRelayKind.WRITE,
			"mutation DeleteForms($a: TopId!, $b: TopId!, $expectedVersion: Int!) {\n"
				+ "  first: deleteRemoteObject(ids: [$a], expectedVersions: [$expectedVersion])\n"
				+ "  second: deleteRemoteObject(ids: [$b])\n}\n"))
			.as("one guarded and one unguarded mutation")
			.anyMatch(problem -> problem.contains("exactly one top-level mutation field"));
		assertThat(problems("rename-form", HarnessRelayKind.WRITE,
			"mutation RenameForm($id: TopId!, $expectedVersion: Int!) {\n"
				+ "  updateRelateForm(inputs: [{id: $id}]) { permissions(start: $expectedVersion) { id } }\n}\n"))
			.as("the variable only outside the mutation field's arguments")
			.anyMatch(problem -> problem.contains("never passes it in updateRelateForm's arguments"));
		assertThat(problems("rename-form", HarnessRelayKind.WRITE,
			"mutation RenameForm($id: TopId!, $expectedVersion: Int!) {\n"
				+ "  ... on Mutation { updateRelateForm(inputs: [{id: $id, expectedVersion: $expectedVersion}]) { id } }\n}\n"))
			.as("a fragment at the root hides the field").anyMatch(problem -> problem.contains("exactly one top-level"));
	}

	// ---- the loader fails closed

	@Test
	void theLoaderFailsClosed() {
		String hash = HarnessRelayRegistry.sha256(CAPABILITIES.getBytes(StandardCharsets.UTF_8));
		assertThat(load(entry("capabilities", "READ", "NONE", "[SUPER, RESELLER]", hash), CAPABILITIES).documents())
			.singleElement().satisfies(document -> {
				assertThat(document.text()).isEqualTo(CAPABILITIES);
				assertThat(document.tiers()).containsExactlyInAnyOrder(HarnessRepositoryActorRole.SUPER,
					HarnessRepositoryActorRole.RESELLER);
			});
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", "0".repeat(64)), CAPABILITIES, "hashes to");
		refused(entry("capabilities", "READ", "SPEND", "[SUPER]", hash), CAPABILITIES, "step-up is NONE");
		refused(entry("capabilities", "READ", "WINDOW", "[SUPER]", hash), CAPABILITIES, "step-up is NONE");
		refused(entry("capabilities", "WRITE", "NONE", "[SUPER]", hash), CAPABILITIES, "step-up is NONE");
		refused(entry("capabilities", "READ", "NONE", "[]", hash), CAPABILITIES, "tiers");
		refused(entry("capabilities", "READ", "NONE", "[MEMBER]", hash), CAPABILITIES, "tiers");
		refused(entry("capabilities", "READ", "NONE", "[UNKNOWN]", hash), CAPABILITIES, "tiers");
		refused(entry("capabilities", "READ", "NONE", "[SUPER, SUPER]", hash), CAPABILITIES, "tiers");
		refused(entry("capabilities", "PEEK", "NONE", "[SUPER]", hash), CAPABILITIES, "kind");
		refused(entry("Capabilities", "READ", "NONE", "[SUPER]", hash), CAPABILITIES, "kebab");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", hash).replace("since: 1.11.0", "since: next"),
			CAPABILITIES, "since");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", hash).replace("    since: 1.11.0\n", ""),
			CAPABILITIES, "since");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", hash) + "    secret: true\n", CAPABILITIES,
			"unknown key");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", hash) + "    kind: WRITE\n", CAPABILITIES,
			"does not parse");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", hash) + entry("capabilities", "READ", "NONE",
			"[SUPER]", hash).replace("documents:\n", ""), CAPABILITIES, "twice");
		refused("documents: []\nextra: 1\n", CAPABILITIES, "exactly the key documents");
		refused("- id: capabilities\n", CAPABILITIES, "exactly the key documents");
		String crlf = CAPABILITIES.replace("\n", "\r\n");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]",
			HarnessRelayRegistry.sha256(crlf.getBytes(StandardCharsets.UTF_8))), crlf, "carriage return");
		assertThatThrownBy(() -> HarnessRelayRegistry.parse(
			entry("capabilities", "READ", "NONE", "[SUPER]", hash).getBytes(StandardCharsets.UTF_8), path -> null))
			.isInstanceOf(HarnessRelayRegistryException.class).hasMessageContaining("missing");
		assertThatThrownBy(() -> HarnessRelayRegistry.parse(
			entry("capabilities", "READ", "NONE", "[SUPER]", hash).getBytes(StandardCharsets.UTF_8),
			path -> new byte[] {(byte) 0xC3, (byte) 0x28}))
			.isInstanceOf(HarnessRelayRegistryException.class).hasMessageContaining("UTF-8");
		assertThatThrownBy(() -> HarnessRelayRegistry.parse("documents: [".getBytes(StandardCharsets.UTF_8),
			path -> null)).isInstanceOf(HarnessRelayRegistryException.class).hasMessageContaining("does not parse");
	}

	@Test
	void theLoaderReadsFilesOnlyAtTheirAreaPath() {
		String hash = HarnessRelayRegistry.sha256(CAPABILITIES.getBytes(StandardCharsets.UTF_8));
		List<String> asked = new ArrayList<>();
		HarnessRelayRegistry.parse(entry("capabilities", "READ", "NONE", "[SUPER]", hash)
			.getBytes(StandardCharsets.UTF_8), path -> {
				asked.add(path);
				return CAPABILITIES.getBytes(StandardCharsets.UTF_8);
			});
		assertThat(asked).containsExactly("relay/tenant/capabilities.graphql");
		refused(entry("capabilities", "READ", "NONE", "[SUPER]", hash).replace("area: tenant", "area: ../tenant"),
			CAPABILITIES, "area");
	}

	// ---- the guard's rules

	/**
	 * What is wrong with a document's text for its id and kind; empty when nothing is.
	 *
	 * @param id   the document's id
	 * @param kind its kind
	 * @param text its text
	 * @return the problems
	 */
	static List<String> problems(String id, HarnessRelayKind kind, String text) {
		List<String> problems = new ArrayList<>();
		Document document;
		try {
			document = Parser.parse(text);
		}
		catch (InvalidSyntaxException e) {
			return List.of("does not parse: " + e.getMessage());
		}
		List<Definition> definitions = document.getDefinitions();
		if (definitions.size() != 1 || !(definitions.getFirst() instanceof OperationDefinition operation)) {
			return List.of("is not exactly one operation (no fragments, no second operation)");
		}
		String name = operationName(id);
		if (!name.equals(operation.getName())) {
			problems.add("the operation is not named " + name);
		}
		OperationDefinition.Operation wanted = kind == HarnessRelayKind.READ ? OperationDefinition.Operation.QUERY
			: OperationDefinition.Operation.MUTATION;
		if (operation.getOperation() != wanted) {
			problems.add("a " + kind + " document is a " + wanted.name().toLowerCase(java.util.Locale.ROOT));
		}
		List<Node<?>> nodes = new ArrayList<>();
		collect(operation, nodes);
		for (Node<?> node : nodes) {
			if (node instanceof Field field && field.getName().startsWith("__") && !"__typename".equals(field.getName())) {
				problems.add("selects introspection: " + field.getName());
			}
			if (node instanceof FragmentSpread) {
				problems.add("is not exactly one operation (a fragment spread)");
			}
		}
		if (kind == HarnessRelayKind.WRITE) {
			List<Selection> roots = operation.getSelectionSet().getSelections();
			if (roots.size() != 1 || !(roots.getFirst() instanceof Field mutation)) {
				problems.add("a WRITE document has exactly one top-level mutation field");
			}
			else if (!mutation.getName().startsWith("create")) {
				boolean declared = operation.getVariableDefinitions().stream()
					.anyMatch(HarnessRelayRegistryGuardTest::isExpectedVersion);
				List<Node<?>> arguments = new ArrayList<>();
				mutation.getArguments().forEach(argument -> collect(argument, arguments));
				if (!declared) {
					problems.add("a WRITE that is not a create declares $expectedVersion: Int!");
				}
				else if (arguments.stream().noneMatch(node -> node instanceof VariableReference reference
					&& "expectedVersion".equals(reference.getName()))) {
					problems.add("declares $expectedVersion but never passes it in " + mutation.getName()
						+ "'s arguments");
				}
			}
		}
		return problems;
	}

	static boolean isExpectedVersion(VariableDefinition definition) {
		return "expectedVersion".equals(definition.getName()) && definition.getType() instanceof NonNullType nonNull
			&& !(nonNull.getType() instanceof ListType) && nonNull.getType() instanceof TypeName type
			&& "Int".equals(type.getName());
	}

	static void collect(Node<?> node, List<Node<?>> into) {
		into.add(node);
		for (Node<?> child : node.getChildren()) {
			collect(child, into);
		}
	}

	/** {@code change-history} is {@code ChangeHistory}: a log line names the document the same way either side. */
	static String operationName(String id) {
		StringBuilder name = new StringBuilder();
		for (String part : id.split("-")) {
			name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
		}
		return name.toString();
	}

	// ---- helpers

	/**
	 * Whether a text parses as an executable GraphQL document: any operation, named or not, with or without comments,
	 * however it is spelled. JSON and prose do not parse as one.
	 */
	static boolean isExecutable(String text) {
		if (text.indexOf('{') < 0) {
			return false;
		}
		try {
			return Parser.parse(text).getDefinitions().stream().anyMatch(OperationDefinition.class::isInstance);
		}
		catch (RuntimeException e) {
			return false;
		}
	}

	/** The string literals and text blocks of a Java source, escapes undone. Comments are skipped. */
	static List<String> stringLiterals(String source) {
		List<String> literals = new ArrayList<>();
		Matcher matcher = Pattern.compile("(?s)//[^\\n]*|/\\*.*?\\*/|'(?:\\\\.|[^'\\\\])'|\"\"\"\\s*\\n(.*?)\"\"\"|\"((?:\\\\.|[^\"\\\\\\n])*)\"")
			.matcher(source);
		while (matcher.find()) {
			String body = matcher.group(1) != null ? matcher.group(1) : matcher.group(2);
			if (body != null) {
				literals.add(body.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\"));
			}
		}
		return literals;
	}

	static String entry(String id, String kind, String stepUp, String tiers, String sha256) {
		return "documents:\n  - id: " + id + "\n    area: tenant\n    description: A test document.\n    kind: " + kind
			+ "\n    stepUp: " + stepUp + "\n    tiers: " + tiers + "\n    since: 1.11.0\n    sha256: " + sha256 + "\n";
	}

	static HarnessRelayRegistry load(String manifest, String text) {
		return HarnessRelayRegistry.parse(manifest.getBytes(StandardCharsets.UTF_8),
			path -> text.getBytes(StandardCharsets.UTF_8));
	}

	static void refused(String manifest, String text, String why) {
		assertThatThrownBy(() -> load(manifest, text)).as(why).isInstanceOf(HarnessRelayRegistryException.class)
			.hasMessageContaining(why);
	}

	static String artifactVersion() {
		try {
			Matcher matcher = Pattern.compile("(?m)^version = '([0-9.]+)'$")
				.matcher(Files.readString(Path.of("build.gradle")));
			assertThat(matcher.find()).as("build.gradle declares a version").isTrue();
			return matcher.group(1);
		}
		catch (IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	static int compareVersions(String left, String right) {
		String[] a = left.split("\\.");
		String[] b = right.split("\\.");
		for (int i = 0; i < 3; i++) {
			int compared = Integer.compare(Integer.parseInt(a[i]), Integer.parseInt(b[i]));
			if (compared != 0) {
				return compared;
			}
		}
		return 0;
	}
}
