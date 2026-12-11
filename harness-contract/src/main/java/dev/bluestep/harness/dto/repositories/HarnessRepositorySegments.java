package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code GET /harness/repositories/{tenantId}/segments}: each kind's counts. {@code 200} for a valid
 * id, whatever web found; {@code 400} for an id that is not {@code U<number>}; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: {@code FOUND} carries one segment for every kind web knows, each once, in
 * {@link HarnessRepositoryKind} order (a newer web's kind binds as UNKNOWN and may repeat); every other state carries
 * none. States sent: {@code FOUND}, {@code TENANT_ABSENT}, {@code FORGE_UNAVAILABLE}.</p>
 *
 * @param tenant   the tenant asked about, {@code U<number>}
 * @param state    what web found; UNKNOWN only as a reader's binding of a newer one
 * @param segments the kinds' counts
 */
public record HarnessRepositorySegments(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryReadState state,
		@NotNull @Size(max = MAX_SEGMENTS) List<@Valid @NotNull HarnessRepositorySegment> segments) {

	/** The most segments one answer carries, room for kinds a newer web adds. */
	public static final int MAX_SEGMENTS = 32;

	/** Every kind this contract knows, in order: what a {@code FOUND} answer carries a segment for. */
	public static final List<HarnessRepositoryKind> KNOWN_KINDS = Stream.of(HarnessRepositoryKind.values())
		.filter(kind -> kind != HarnessRepositoryKind.UNKNOWN).toList();

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessRepositorySegments {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		segments = List.copyOf(Objects.requireNonNull(segments, "segments"));
	}

	/**
	 * An answer with no segments, for a state that carries none.
	 *
	 * @param tenant the tenant asked about
	 * @param state  the state
	 * @return the answer
	 */
	public static HarnessRepositorySegments without(String tenant, HarnessRepositoryReadState state) {
		return new HarnessRepositorySegments(tenant, state, List.of());
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the segments must agree with the state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FOUND -> segments.stream().map(HarnessRepositorySegment::kind)
				.filter(kind -> kind != HarnessRepositoryKind.UNKNOWN).toList().equals(KNOWN_KINDS);
			case TENANT_ABSENT, NOT_FOUND, FORGE_UNAVAILABLE, CURSOR_INVALID -> segments.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
