package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * A version requirement as a consumer states it: a branch to follow, a version range to stay within, or a commit to
 * stay at. It is what decides whether a push affects the consumer: a branch requirement follows a push to that
 * branch, a range requirement a newer tag within it, and a commit requirement never.
 *
 * @param kind  how it is stated; UNKNOWN only as a reader's binding of a newer one
 * @param value the branch name, the range as written, or the full commit sha
 */
public record HarnessRequirement(@NotNull HarnessRequirementKind kind, @NotBlank String value) {

	/** Requires both. */
	public HarnessRequirement {
		Objects.requireNonNull(kind, "kind");
		Objects.requireNonNull(value, "value");
	}

	/**
	 * Whether a commit requirement's value is a full commit sha ({@code UNKNOWN} is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a commit requirement's value must be a full commit sha")
	public boolean isValueConsistentWithKind() {
		return kind != HarnessRequirementKind.COMMIT || value.matches(HarnessCommitSha.PATTERN);
	}
}
