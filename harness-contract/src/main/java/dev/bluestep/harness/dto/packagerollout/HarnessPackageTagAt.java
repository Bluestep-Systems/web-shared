package dev.bluestep.harness.dto.packagerollout;

import java.util.Objects;

import dev.bluestep.harness.dto.packagepromotion.HarnessCommitSha;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * A version tag a push adds, and the commit it points at. The commit need not be the pending one: a push may tag a
 * commit already on master.
 *
 * @param tag    the tag
 * @param commit the commit it points at
 */
public record HarnessPackageTagAt(@NotNull @Valid HarnessPackageTag tag, @NotNull @Valid HarnessCommitSha commit) {

	/** Requires both. */
	public HarnessPackageTagAt {
		Objects.requireNonNull(tag, "tag");
		Objects.requireNonNull(commit, "commit");
	}
}
