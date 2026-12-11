package dev.bluestep.harness.dto.repositories;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * One kind's counts, for Console's segment control.
 *
 * @param kind           the kind; UNKNOWN only as a reader's binding of a newer one
 * @param total          its rows, as a list of the kind with no search would count them
 * @param needsAttention those whose health is not {@link HarnessRepositoryHealth#OK}
 */
public record HarnessRepositorySegment(
		@NotNull HarnessRepositoryKind kind,
		@PositiveOrZero int total,
		@PositiveOrZero int needsAttention) {

	/** Requires the kind. */
	public HarnessRepositorySegment {
		Objects.requireNonNull(kind, "kind");
	}

	/**
	 * No more rows need attention than there are.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether {@code needsAttention <= total}
	 */
	@JsonIgnore
	@AssertTrue(message = "needsAttention is at most total")
	public boolean isAttentionWithinTotal() {
		return needsAttention <= total;
	}
}
