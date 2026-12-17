package dev.bluestep.global.dto.ai;

import java.util.Optional;
import java.util.OptionalInt;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Preflight authorization result. The spend budget is enforced server-side and not
 * echoed here; {@code maxIterations} is the per-turn loop guard the caller honors.
 *
 * <p>The two optional components are complementary: an authorized result carries a
 * {@code maxIterations} and no {@code denialCode}; a denied result carries a
 * {@code denialCode} and no {@code maxIterations}.</p>
 *
 * <p>{@code maxTokens} (6.60.0, key {@code "k"}) is the output ceiling the scope's config row sets
 * for each model request in the turn, present only on an authorized result whose row names one.
 * It is written only when present, so a response without it is byte-identical to the one every
 * earlier release emitted, and a caller that predates it never sees the key.</p>
 */
public record AiPreflightResponse(
		@JsonProperty("a") boolean authorized,
		@JsonProperty("t") String trackingId,
		@JsonProperty("d") @Nullable AiDenialCode denialCode,
		@JsonProperty("i") @Nullable Integer maxIterations,
		@JsonProperty("k") @JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer maxTokens) {

	/** A result that carries no output ceiling, as every release before 6.60.0 built one. */
	public AiPreflightResponse(final boolean authorized, final String trackingId,
			final @Nullable AiDenialCode denialCode, final @Nullable Integer maxIterations) {
		this(authorized, trackingId, denialCode, maxIterations, null);
	}

	/** {@link #denialCode}, as an {@code Optional}: present exactly when the call was denied. */
	public Optional<AiDenialCode> optDenialCode() {
		return Optional.ofNullable(denialCode);
	}

	/** {@link #maxIterations}, as an {@code OptionalInt}: present exactly when the call was authorized. */
	public OptionalInt optMaxIterations() {
		return maxIterations == null ? OptionalInt.empty() : OptionalInt.of(maxIterations);
	}

	/**
	 * {@link #maxTokens}, as an {@code OptionalInt}: present when the scope's config row sets an output
	 * ceiling, empty when the caller's own default applies.
	 */
	public OptionalInt optMaxTokens() {
		return maxTokens == null ? OptionalInt.empty() : OptionalInt.of(maxTokens);
	}
}
