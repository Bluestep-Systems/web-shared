package dev.bluestep.rollout;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import dev.bluestep.harness.dto.packagerollout.HarnessSetName;

/**
 * Which call of the package-rollout surface the claims are for (Codex round 1, Finding 1): the operation and, for a
 * tenant's call, the tenant and the sets. Signed with the rest of the claims, so a signature made for one operation,
 * tenant or selection of sets drives exactly that call and no other: not a test's signature for an apply, not one
 * tenant's for another's, not three named sets widened to every set.
 */
public sealed interface RolloutCall {

	/**
	 * The operation's name on the claims' {@code operation=} line.
	 *
	 * @return the wire name
	 */
	String operationName();

	/**
	 * A call about the package itself, for no tenant.
	 *
	 * @param operation the tree check or the consumer scan
	 */
	record OfPackage(PackageOperation operation) implements RolloutCall {

		/** Requires the operation. */
		public OfPackage {
			Objects.requireNonNull(operation, "operation");
		}

		@Override
		public String operationName() {
			return operation.wireName();
		}
	}

	/**
	 * A call that moves, or tests moving, one tenant's sets.
	 *
	 * @param operation the test or the apply
	 * @param tenant    the tenant, as the path names it
	 * @param sets      the sets the request selects, ascending by name, each once; empty is the request's own "every
	 *                  set of the tenant that runs the package", and is then what was signed
	 */
	record InTenant(TenantOperation operation, RolloutTenant tenant, List<HarnessSetName> sets) implements RolloutCall {

		private static final Comparator<HarnessSetName> BY_NAME = Comparator.comparing(HarnessSetName::value);

		/**
		 * Requires every component and sets each named once; sorts the sets, so the claims and their encoding are
		 * one-to-one.
		 */
		public InTenant {
			Objects.requireNonNull(operation, "operation");
			Objects.requireNonNull(tenant, "tenant");
			List<HarnessSetName> sorted = new ArrayList<>(sets);
			sorted.forEach(set -> Objects.requireNonNull(set, "set"));
			sorted.sort(BY_NAME);
			for (int i = 1; i < sorted.size(); i++) {
				if (sorted.get(i - 1).equals(sorted.get(i))) {
					throw new IllegalArgumentException("a set is named twice");
				}
			}
			sets = List.copyOf(sorted);
		}

		@Override
		public String operationName() {
			return operation.wireName();
		}

		/**
		 * Whether a request for {@code requested} in {@code asked} by {@code operationAsked} is exactly this call: the
		 * same operation, the same tenant, and the same sets in any order, none repeated. An empty selection matches only
		 * an empty selection.
		 *
		 * @param operationAsked the operation the request was made to
		 * @param asked          the tenant its path names
		 * @param requested      the sets its body selects
		 * @return whether the claims cover exactly that request
		 */
		public boolean covers(TenantOperation operationAsked, RolloutTenant asked, List<HarnessSetName> requested) {
			Set<HarnessSetName> selected = Set.copyOf(requested);
			return operation == operationAsked && tenant.equals(asked) && selected.size() == requested.size()
					&& selected.equals(Set.copyOf(sets));
		}

		static Comparator<HarnessSetName> byName() {
			return BY_NAME;
		}
	}

	/** The calls about the package itself. */
	enum PackageOperation {

		/** {@code POST package-check}: one namespace's web checks the pushed tree. */
		CHECK("check"),

		/** {@code GET consumers}: every namespace's web asked who runs the package. */
		CONSUMERS("consumers");

		private final String wireName;

		PackageOperation(String wireName) {
			this.wireName = wireName;
		}

		/** The name on the claims' {@code operation=} line. */
		public String wireName() {
			return wireName;
		}
	}

	/** The calls about one tenant. */
	enum TenantOperation {

		/** {@code POST {tenantId}/test}: the tenant's rollout tested; nothing written. */
		TEST("test"),

		/** {@code POST {tenantId}/apply}: the tenant's rollout applied. */
		APPLY("apply");

		private final String wireName;

		TenantOperation(String wireName) {
			this.wireName = wireName;
		}

		/** The name on the claims' {@code operation=} line. */
		public String wireName() {
			return wireName;
		}
	}
}
