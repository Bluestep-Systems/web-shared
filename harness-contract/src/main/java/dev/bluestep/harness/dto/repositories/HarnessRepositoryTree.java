package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST /harness/repositories/{tenantId}/tree}: a repository's files at a ref, sorted by path.
 * {@code 200} for a valid id and body, whatever web found; {@code 400} otherwise; {@code Cache-Control: no-store}.
 *
 * <p>The tree is cut at {@value #MAX_ENTRIES} entries (web's {@code GitController.MAX_TREE_ENTRIES}), and the cut is
 * always said: {@code truncated} is true exactly when more files exist than the answer carries.</p>
 *
 * <p>State and content agree: {@code FOUND} carries the ref as read and the commit it named; every other state carries
 * nothing. States sent: {@code FOUND}, {@code TENANT_ABSENT}, {@code NOT_FOUND} (no such repository, ref or commit, an
 * id web's listing would not carry, or a repository with no commits), {@code FORGE_UNAVAILABLE}.</p>
 *
 * @param tenant    the tenant asked about, {@code U<number>}
 * @param state     what web found; UNKNOWN only as a reader's binding of a newer one
 * @param ref       one element with {@code FOUND}, the ref read (the default branch's name, as the forge holds it, when
 *                  the request named none; {@link HarnessRepositoryRules#DISPLAY_REF_PATTERN})
 * @param commit    one element with {@code FOUND}, the commit the ref named, so a later read can pin it
 * @param entries   the files, sorted by path, at most {@value #MAX_ENTRIES}
 * @param truncated whether files were cut
 */
public record HarnessRepositoryTree(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryReadState state,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.DISPLAY_REF_PATTERN) String> ref,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.SHA_PATTERN) String> commit,
		@NotNull @Size(max = MAX_ENTRIES) List<@Valid @NotNull HarnessRepositoryTreeEntry> entries,
		boolean truncated) {

	/** The most entries one answer carries. */
	public static final int MAX_ENTRIES = 10_000;

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessRepositoryTree {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		ref = List.copyOf(Objects.requireNonNull(ref, "ref"));
		commit = List.copyOf(Objects.requireNonNull(commit, "commit"));
		entries = List.copyOf(Objects.requireNonNull(entries, "entries"));
	}

	/**
	 * An answer with no tree, for a state that carries none.
	 *
	 * @param tenant the tenant asked about
	 * @param state  the state
	 * @return the answer
	 */
	public static HarnessRepositoryTree without(String tenant, HarnessRepositoryReadState state) {
		return new HarnessRepositoryTree(tenant, state, List.of(), List.of(), List.of(), false);
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the tree must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FOUND -> ref.size() == 1 && commit.size() == 1 && (!truncated || entries.size() == MAX_ENTRIES);
			case TENANT_ABSENT, NOT_FOUND, FORGE_UNAVAILABLE, CURSOR_INVALID ->
				ref.isEmpty() && commit.isEmpty() && entries.isEmpty() && !truncated;
			case UNKNOWN -> true;
		};
	}
}
