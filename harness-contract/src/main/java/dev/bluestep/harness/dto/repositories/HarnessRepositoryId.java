package dev.bluestep.harness.dto.repositories;

import java.util.Objects;
import java.util.regex.Pattern;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * A repository's id on this wire, as web mints it in a list answer: {@code <KIND>:<name>}, the kind's wire name and the
 * repository's name on the forge (for a {@link HarnessRepositoryHealth#MISSING} row, the name it would have), for example
 * {@code SCRIPT:530021___46479}, {@code KNOWLEDGE_BASE:kb-handbook}, {@code GENERAL:site} or
 * {@code SCHEMA_HISTORY:history}. A bare string on the wire.
 *
 * <p><b>What it can address.</b> No tenant, schema or forge org is in an id: web resolves it only in the path's tenant,
 * in the org that tenant and the kind give, and the name is one forge-safe path segment
 * ({@link HarnessRepositoryRules#FORGE_NAME_PATTERN}), so it cannot reach another org. web answers {@code NOT_FOUND} for
 * an id its own listing of that tenant and kind would not carry (so {@code SCRIPT:kb-handbook} finds nothing, though
 * both live in the same org). The id is not secret and needs not be: whoever holds one can use it only against a
 * tenant the gateway has already scoped them to.</p>
 *
 * <p>A newer web's kind still binds ({@link #kind()} is then {@link HarnessRepositoryKind#UNKNOWN}); a request may not
 * name one ({@link #isKnownKind()}).</p>
 *
 * @param value the id, by {@link HarnessRepositoryRules#ID_PATTERN}
 */
public record HarnessRepositoryId(
		@jakarta.validation.constraints.Pattern(regexp = HarnessRepositoryRules.ID_PATTERN) @JsonValue String value) {

	private static final Pattern COMPILED = Pattern.compile(HarnessRepositoryRules.ID_PATTERN);

	/** Requires the id's shape. */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public HarnessRepositoryId {
		Objects.requireNonNull(value, "value");
		if (!COMPILED.matcher(value).matches()) {
			throw new IllegalArgumentException("not a repository id");
		}
	}

	/**
	 * The id of a repository of a kind this contract knows.
	 *
	 * @param kind the kind, never {@link HarnessRepositoryKind#UNKNOWN}
	 * @param name the repository's name on the forge
	 * @return the id
	 * @throws IllegalArgumentException for {@link HarnessRepositoryKind#UNKNOWN} or a name that is not forge-safe
	 */
	public static HarnessRepositoryId of(HarnessRepositoryKind kind, String name) {
		if (kind == HarnessRepositoryKind.UNKNOWN) {
			throw new IllegalArgumentException("an id names a known kind");
		}
		return new HarnessRepositoryId(kind.name() + HarnessRepositoryRules.ID_SEPARATOR + name);
	}

	/**
	 * The kind the id names.
	 *
	 * @return the kind; {@link HarnessRepositoryKind#UNKNOWN} for one a newer web minted
	 */
	public HarnessRepositoryKind kind() {
		return HarnessRepositoryKind.fromWire(value.substring(0, value.indexOf(HarnessRepositoryRules.ID_SEPARATOR)));
	}

	/**
	 * The repository's name on the forge.
	 *
	 * @return the name, forge-safe
	 */
	public String name() {
		return value.substring(value.indexOf(HarnessRepositoryRules.ID_SEPARATOR) + 1);
	}

	/**
	 * Whether the id names a kind this contract knows: what a request must.
	 *
	 * <p>No wire property: the id travels as its {@link #value()} alone ({@code @JsonValue}). A request's own
	 * {@code @AssertTrue} calls it.</p>
	 *
	 * @return whether {@link #kind()} is not {@link HarnessRepositoryKind#UNKNOWN}
	 */
	public boolean isKnownKind() {
		return kind() != HarnessRepositoryKind.UNKNOWN;
	}
}
