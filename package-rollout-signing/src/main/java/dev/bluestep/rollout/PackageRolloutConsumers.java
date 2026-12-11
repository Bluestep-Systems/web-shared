package dev.bluestep.rollout;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.dto.packagerollout.HarnessConsumerTenant;
import dev.bluestep.harness.dto.packagerollout.HarnessPackageName;
import dev.bluestep.harness.dto.packagerollout.HarnessUnreadableConsumer;

/**
 * Who in the whole fleet runs a package (6.42.0, {@code GET /package-rollout/consumers?package=}): every namespace's
 * web asked ({@code GET /harness/package-consumers}, harness 1.5.0), and their answers put together. A scan, not a
 * store (R-104).
 *
 * <p>Nothing is dropped (R-108): a tenant or set a namespace's web could not read is in {@link #unreadable} as that web
 * listed it, and a namespace that gave no usable answer at all is in {@link #unreadableNamespaces}. Only an answer
 * with both empty ({@link #complete()}) says who runs the package; a caller that needs the whole answer refuses
 * otherwise.</p>
 *
 * @param pkg                  the package asked about
 * @param tenants              every tenant that runs it, with its sets, as the namespaces answered (by namespace,
 *                             then as each listed them)
 * @param unreadable           every tenant or set a namespace's web could not read
 * @param unreadableNamespaces every namespace that gave no usable answer
 * @param namespacesAsked      how many namespaces were asked: the fleet's, every one
 */
public record PackageRolloutConsumers(HarnessPackageName pkg, List<HarnessConsumerTenant> tenants,
		List<HarnessUnreadableConsumer> unreadable, List<UnreadableNamespace> unreadableNamespaces,
		int namespacesAsked) {

	/** Requires every component, and copies the lists. */
	public PackageRolloutConsumers {
		Objects.requireNonNull(pkg, "pkg");
		tenants = List.copyOf(tenants);
		unreadable = List.copyOf(unreadable);
		unreadableNamespaces = List.copyOf(unreadableNamespaces);
		if (namespacesAsked < 0) {
			throw new IllegalArgumentException("a negative count of namespaces");
		}
	}

	/**
	 * Whether every namespace answered and read every tenant and set: only then does the answer say who runs the package.
	 *
	 * <p>{@code @JsonIgnore}: derived, and no wire property.</p>
	 *
	 * @return whether nothing is unreadable
	 */
	@JsonIgnore
	public boolean complete() {
		return unreadable.isEmpty() && unreadableNamespaces.isEmpty();
	}
}
