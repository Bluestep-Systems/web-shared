package dev.bluestep.harness.dto.packagerollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * A tenant, or one of its manifest sets, that web could not read, so it is not known whether it runs the package. The
 * answer lists them so a gateway can refuse a push it cannot vouch for (fail closed) instead of treating them as
 * consumers that do not exist.
 *
 * @param tenant  the tenant, {@code U<number>}
 * @param set     at most one element: the manifest set that could not be read; empty when the whole tenant could not
 * @param reason  why, for a client to branch on; UNKNOWN only as a reader's binding of a newer one
 * @param message why, in words, one line of plain text
 */
public record HarnessUnreadableConsumer(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull List<@Valid @NotNull HarnessSetName> set,
		@NotNull HarnessUnreadableReason reason,
		@NotNull String message) {

	/** Requires every component, and copies the list. */
	public HarnessUnreadableConsumer {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(reason, "reason");
		Objects.requireNonNull(message, "message");
		set = List.copyOf(set);
	}

	/**
	 * Whether the set is at most one element.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it is
	 */
	@JsonIgnore
	@AssertTrue(message = "an unreadable entry names at most one set")
	public boolean isSetAtMostOne() {
		return set.size() <= 1;
	}
}
