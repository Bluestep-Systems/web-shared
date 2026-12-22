package dev.bluestep.harness.relay;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;
import org.snakeyaml.engine.v2.api.Load;
import org.snakeyaml.engine.v2.api.LoadSettings;
import org.snakeyaml.engine.v2.exceptions.YamlEngineException;

import dev.bluestep.harness.dto.repositories.HarnessRepositoryActorRole;
import dev.bluestep.harness.dto.tenantrelay.HarnessRelayDocumentRef;

/**
 * The tenant relay's allow-list: every GraphQL document the relay may run, each reviewed and classified, shipped in
 * this artifact so web, web-global's app and its gateway read one definition. web runs a document only if it is here
 * by the id and hash a call names ({@link #resolve}); the gateway chooses a document by the Console root it serves,
 * never by anything the browser sends.
 *
 * <p>The manifest is {@code relay/relay-documents.yaml}; each document's text is {@code relay/<area>/<id>.graphql}. The
 * manifest pins each text's SHA-256, so a changed document is a changed manifest line too, and both need the security
 * review {@code harness-contract/README.md} requires for {@code relay/}. Loading fails closed
 * ({@link HarnessRelayRegistryException}) on anything incomplete or inconsistent:</p>
 * <ul>
 *   <li>a manifest that is not a mapping with exactly the key {@code documents}, or an entry with a key missing, unknown
 *   or not a string (tiers: a list of strings);</li>
 *   <li>an id or area not lower kebab case, an id used twice, a {@code since} that is not a version;</li>
 *   <li>a {@code READ} document whose step-up is not {@code NONE}, a {@code WRITE} document whose step-up is
 *   {@code NONE}, empty tiers, or a tier other than {@code SUPER} and {@code RESELLER};</li>
 *   <li>a file that is missing, empty, not UTF-8, carries a byte order mark or a carriage return, or does not hash to the
 *   manifest's {@code sha256}.</li>
 * </ul>
 * <p>What only a GraphQL parser can check (one operation, its type matching the kind, {@code $expectedVersion} on
 * writes) is this artifact's guard test, and web's build test validates every document against web's own schema.</p>
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
public final class HarnessRelayRegistry {

	/** Where the manifest is, on this artifact's classpath. */
	public static final String MANIFEST = "relay/relay-documents.yaml";

	/** Lower kebab case, at most 64 characters: an id or an area. */
	public static final Pattern NAME = Pattern.compile(HarnessRelayDocumentRef.ID_PATTERN);

	/** A {@code since}: a harness-contract version. */
	public static final Pattern VERSION = Pattern.compile("^(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)\\.(0|[1-9][0-9]*)$");

	private static final List<String> KEYS = List.of("id", "area", "description", "kind", "stepUp", "tiers", "since",
		"sha256");

	private static final int MAX_DESCRIPTION_LENGTH = 500;

	private static volatile @Nullable HarnessRelayRegistry shipped;

	private final Map<String, HarnessRelayDocument> byId;

	private HarnessRelayRegistry(Map<String, HarnessRelayDocument> byId) {
		this.byId = byId;
	}

	/**
	 * The registry this artifact ships, read once and kept.
	 *
	 * @return the registry
	 * @throws HarnessRelayRegistryException when it is not one this artifact can serve
	 */
	public static HarnessRelayRegistry shipped() {
		HarnessRelayRegistry registry = shipped;
		if (registry == null) {
			synchronized (HarnessRelayRegistry.class) {
				registry = shipped;
				if (registry == null) {
					byte[] manifest = read(MANIFEST);
					if (manifest == null) {
						throw new HarnessRelayRegistryException(MANIFEST + " is missing");
					}
					registry = parse(manifest, HarnessRelayRegistry::read);
					shipped = registry;
				}
			}
		}
		return registry;
	}

	/**
	 * Every document, in the manifest's order.
	 *
	 * @return the documents
	 */
	public List<HarnessRelayDocument> documents() {
		return List.copyOf(byId.values());
	}

	/**
	 * The document of an id.
	 *
	 * @param id the id
	 * @return the document, or empty when there is none
	 */
	public Optional<HarnessRelayDocument> byId(String id) {
		return Optional.ofNullable(byId.get(id));
	}

	/**
	 * The document a relay call names: one of that id whose text hashes to exactly that hash. This is the only lookup
	 * web may run a call by, and web runs the document only when the call's negotiated tag is at least its
	 * {@link HarnessRelayDocument#since()}.
	 *
	 * @param ref what the call names
	 * @return the document, or empty when there is none (the call's outcome is {@code DOCUMENT_UNKNOWN})
	 */
	public Optional<HarnessRelayDocument> resolve(HarnessRelayDocumentRef ref) {
		return byId(ref.id()).filter(document -> MessageDigest.isEqual(
			document.sha256().getBytes(StandardCharsets.US_ASCII), ref.sha256().getBytes(StandardCharsets.US_ASCII)));
	}

	/**
	 * Where a document's text is.
	 *
	 * @param area its area
	 * @param id   its id
	 * @return {@code relay/<area>/<id>.graphql}
	 */
	static String resourceOf(String area, String id) {
		return "relay/" + area + "/" + id + ".graphql";
	}

	/**
	 * The SHA-256 of some bytes, lowercase hex.
	 *
	 * @param bytes the bytes
	 * @return the hash
	 */
	public static String sha256(byte[] bytes) {
		try {
			return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("every JDK has SHA-256", e);
		}
	}

	/**
	 * Builds a registry from a manifest and a reader of the documents' files: the loader, open to this package's tests
	 * so a broken registry can be shown to fail.
	 *
	 * @param manifest the manifest's bytes
	 * @param files    the bytes of a resource path, or {@code null} when there is no such file
	 * @return the registry
	 * @throws HarnessRelayRegistryException when the registry is not one this artifact can serve
	 */
	static HarnessRelayRegistry parse(byte[] manifest, Function<String, byte @Nullable []> files) {
		Object root;
		try {
			LoadSettings settings = LoadSettings.builder().setAllowDuplicateKeys(false).setAllowRecursiveKeys(false)
				.setLabel(MANIFEST).build();
			root = new Load(settings).loadFromString(text(MANIFEST, manifest));
		}
		catch (YamlEngineException e) {
			throw new HarnessRelayRegistryException(MANIFEST + " does not parse: " + e.getMessage());
		}
		if (!(root instanceof Map<?, ?> top) || top.size() != 1 || !(top.get("documents") instanceof List<?> entries)) {
			throw new HarnessRelayRegistryException(MANIFEST + " must be a mapping with exactly the key documents, a list");
		}
		Map<String, HarnessRelayDocument> byId = new LinkedHashMap<>();
		for (int i = 0; i < entries.size(); i++) {
			HarnessRelayDocument document = document(i, entries.get(i), files);
			if (byId.putIfAbsent(document.id(), document) != null) {
				throw new HarnessRelayRegistryException("document " + document.id() + " is listed twice");
			}
		}
		return new HarnessRelayRegistry(Collections.unmodifiableMap(byId));
	}

	private static HarnessRelayDocument document(int index, @Nullable Object entry,
			Function<String, byte @Nullable []> files) {
		String where = "documents[" + index + "]";
		if (!(entry instanceof Map<?, ?> fields)) {
			throw new HarnessRelayRegistryException(where + " is not a mapping");
		}
		for (Object key : fields.keySet()) {
			if (!KEYS.contains(key)) {
				throw new HarnessRelayRegistryException(where + " has an unknown key: " + key);
			}
		}
		String id = string(where, fields, "id");
		where = "document " + id;
		if (!NAME.matcher(id).matches()) {
			throw new HarnessRelayRegistryException(where + ": the id is not lower kebab case");
		}
		String area = string(where, fields, "area");
		if (!NAME.matcher(area).matches()) {
			throw new HarnessRelayRegistryException(where + ": the area is not lower kebab case");
		}
		String description = string(where, fields, "description");
		if (description.isBlank() || description.length() > MAX_DESCRIPTION_LENGTH) {
			throw new HarnessRelayRegistryException(where + ": the description is empty or too long");
		}
		HarnessRelayKind kind = constant(where, "kind", string(where, fields, "kind"), HarnessRelayKind.class);
		HarnessRelayStepUp stepUp = constant(where, "stepUp", string(where, fields, "stepUp"), HarnessRelayStepUp.class);
		if ((kind == HarnessRelayKind.READ) != (stepUp == HarnessRelayStepUp.NONE)) {
			throw new HarnessRelayRegistryException(where + ": a READ document's step-up is NONE, and only a READ document's");
		}
		Set<HarnessRepositoryActorRole> tiers = tiers(where, fields.get("tiers"));
		String since = string(where, fields, "since");
		if (!VERSION.matcher(since).matches()) {
			throw new HarnessRelayRegistryException(where + ": since is not a version");
		}
		String sha256 = string(where, fields, "sha256");
		if (!sha256.matches(HarnessRelayDocumentRef.SHA256_PATTERN)) {
			throw new HarnessRelayRegistryException(where + ": sha256 is not 64 lowercase hex digits");
		}
		String resource = resourceOf(area, id);
		byte[] bytes = files.apply(resource);
		if (bytes == null) {
			throw new HarnessRelayRegistryException(where + ": " + resource + " is missing");
		}
		String text = text(resource, bytes);
		if (text.isBlank() || text.startsWith("\uFEFF") || text.indexOf('\r') >= 0) {
			throw new HarnessRelayRegistryException(where + ": " + resource
				+ " is empty, or carries a byte order mark or a carriage return");
		}
		String actual = sha256(bytes);
		if (!actual.equals(sha256)) {
			throw new HarnessRelayRegistryException(where + ": " + resource + " hashes to " + actual
				+ ", not the manifest's " + sha256);
		}
		return new HarnessRelayDocument(id, area, description, kind, stepUp, tiers, since, text, sha256);
	}

	private static String string(String where, Map<?, ?> fields, String key) {
		if (!(fields.get(key) instanceof String value)) {
			throw new HarnessRelayRegistryException(where + ": " + key + " is missing or not a string");
		}
		return value;
	}

	private static <E extends Enum<E>> E constant(String where, String key, String value, Class<E> type) {
		for (E constant : type.getEnumConstants()) {
			if (constant.name().equals(value)) {
				return constant;
			}
		}
		throw new HarnessRelayRegistryException(where + ": " + key + " is not one of " + EnumSet.allOf(type));
	}

	private static Set<HarnessRepositoryActorRole> tiers(String where, @Nullable Object value) {
		if (!(value instanceof List<?> names) || names.isEmpty()) {
			throw new HarnessRelayRegistryException(where + ": tiers is missing or empty");
		}
		List<HarnessRepositoryActorRole> tiers = new ArrayList<>();
		for (Object name : names) {
			if (!(name instanceof String text)) {
				throw new HarnessRelayRegistryException(where + ": a tier is not a string");
			}
			HarnessRepositoryActorRole tier = constant(where, "tiers", text, HarnessRepositoryActorRole.class);
			if (tier == HarnessRepositoryActorRole.UNKNOWN || tiers.contains(tier)) {
				throw new HarnessRelayRegistryException(where + ": tiers are SUPER and RESELLER, each at most once");
			}
			tiers.add(tier);
		}
		return Set.copyOf(tiers);
	}

	private static String text(String resource, byte[] bytes) {
		try {
			return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
				.onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(bytes)).toString();
		}
		catch (CharacterCodingException e) {
			throw new HarnessRelayRegistryException(resource + " is not UTF-8");
		}
	}

	private static byte @Nullable [] read(String resource) {
		try (InputStream in = HarnessRelayRegistry.class.getResourceAsStream("/" + resource)) {
			return in == null ? null : in.readAllBytes();
		}
		catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** {@return the documents' ids, for a log line} */
	@Override
	public String toString() {
		return "HarnessRelayRegistry" + byId.keySet();
	}
}
