package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

/**
 * One problem the tenant-free check found in a pushed package tree.
 *
 * @param code    what is wrong, for a client to branch on; UNKNOWN only as a reader's binding of a newer one
 * @param message the problem in words, one line of plain text
 * @param path    at most one element: the path in the tree the problem is at; empty when it is about the tree as a whole
 */
public record HarnessPackageFinding(@NotNull HarnessPackageFindingCode code, @NotNull String message,
		@NotNull List<@NotNull String> path) {

	/** Requires every component, and copies the list. */
	public HarnessPackageFinding {
		Objects.requireNonNull(code, "code");
		Objects.requireNonNull(message, "message");
		path = List.copyOf(path);
	}

	/**
	 * Whether the path is at most one element.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "a finding names at most one path")
	public boolean isPathAtMostOne() {
		return path.size() <= 1;
	}
}
