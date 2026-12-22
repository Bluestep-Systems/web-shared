package dev.bluestep.harness.testing;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

/**
 * The cases web-global's classification of a tenant GraphQL document and web's own check of it must agree on
 * (harness-contract 1.12.0): which operation a call runs, of which type, and which documents are refused before anything
 * runs. web-global classifies, and refuses, before forwarding; web parses again and refuses whatever web-global would
 * have. Each side runs every case in its own tests with its own GraphQL parser, so the two cannot drift apart unseen.
 *
 * <p>The rules:
 * <ul>
 *   <li>The operation is the one {@code operationName} names, or the document's only one. Anything else, including a
 *       document with no operation, is {@link Reason#NO_OPERATION_SELECTED}.</li>
 *   <li>Text that does not parse, and so an empty document or one of whitespace and comments only, is
 *       {@link Reason#PARSE_FAILED}.</li>
 *   <li>A subscription is {@link Reason#SUBSCRIPTION}.</li>
 *   <li>A mutation runs exactly one root field (the ruling of 2026-12-21), counted by response key (the alias, else the
 *       name) after following fragment spreads and inline fragments, so one field written twice is one field.
 *       Introspection fields ({@code __typename}) are not counted: they change nothing. A mutation of
 *       {@code __typename} alone therefore has no field to run and is refused; {@code __typename} beside one real field
 *       is that one field. A field under {@code @skip} or {@code @include} is counted: whether it runs depends on the
 *       variables, and the count, like the step-up class, is decided from the text alone. The mutation must come to
 *       one response key and one schema name both (one key over two names is two fields, decided here and not left to
 *       the engine's field-merging rule). Anything else is {@link Reason#MUTATION_ROOT_FIELDS}.</li>
 *   <li>A mutation's one field is named by its schema name, never its alias ({@code mutationField} on the wire): the
 *       step-up is decided by the name.</li>
 * </ul>
 */
public final class TenantGraphQlClassificationCases {

	/**
	 * What a case comes to by classification. Classification decides from the text alone; a document it lets through
	 * can still fail validation against the tenant's schema, which web answers as {@code DOCUMENT_INVALID}.
	 */
	public enum Expected {
		/** Runs as a query. */
		QUERY,
		/** Runs as a mutation: exactly one root field, which {@code mutationField} names. */
		MUTATION,
		/** Refused before anything runs. */
		REFUSED
	}

	/** Why a refused case is refused. */
	public enum Reason {
		/** The text does not parse: an empty document, or whitespace and comments only, among others. */
		PARSE_FAILED,
		/** No one operation is selected: none, several and none named, or the name names none. */
		NO_OPERATION_SELECTED,
		/** The operation is a subscription. */
		SUBSCRIPTION,
		/** The mutation runs other than exactly one root field, introspection fields not counted. */
		MUTATION_ROOT_FIELDS
	}

	/**
	 * One case.
	 *
	 * @param name          what it shows, unique among the cases
	 * @param document      the document's text
	 * @param operationName the call's operation name, if it gives one (at most one, as on the wire)
	 * @param expected      what it comes to
	 * @param reason        why it is refused, one entry exactly when {@link Expected#REFUSED}
	 * @param rootFields    the distinct root field names, fragments followed, in order of first appearance,
	 *                      introspection fields included; empty when refused
	 * @param mutationField for a mutation, the schema name of its one root field, as {@code mutationField} carries it;
	 *                      empty otherwise
	 */
	public record Case(String name, String document, List<String> operationName, Expected expected,
			List<Reason> reason, List<String> rootFields, List<String> mutationField) {

		/** Holds the parts together. */
		public Case {
			Objects.requireNonNull(name, "name");
			Objects.requireNonNull(document, "document");
			operationName = List.copyOf(operationName);
			Objects.requireNonNull(expected, "expected");
			reason = List.copyOf(reason);
			rootFields = List.copyOf(rootFields);
			if ((expected == Expected.REFUSED) != (reason.size() == 1) || reason.size() > 1) {
				throw new IllegalArgumentException(name + ": a reason exactly when refused");
			}
			if ((expected == Expected.REFUSED) != rootFields.isEmpty()) {
				throw new IllegalArgumentException(name + ": root fields exactly when it runs");
			}
			mutationField = List.copyOf(mutationField);
			if ((expected == Expected.MUTATION) != (mutationField.size() == 1) || mutationField.size() > 1) {
				throw new IllegalArgumentException(name + ": a mutation field exactly for a mutation");
			}
		}

		@Override
		public String toString() {
			return name;
		}
	}

	private static final String QUERY_AND_MUTATION = "query Read { adminScope { organizationAdmin } } "
		+ "mutation Write { dismissGlobalMessage(key: \"k\") }";

	/** Every case. */
	public static final List<Case> CASES = List.of(
		// ---- what runs ----
		runs("one named query", "query Q { adminScope { organizationAdmin } }", null, Expected.QUERY, "adminScope"),
		runs("one anonymous query, shorthand",
			"{ adminScope { organizationAdmin } history(id: \"1___1\") { totalCount } }", null, Expected.QUERY,
			"adminScope", "history"),
		runs("a query's fields through a fragment and an inline fragment",
			"query Q { ...A ... on Query { history(id: \"1___1\") { totalCount } } } "
				+ "fragment A on Query { scope: adminScope { organizationAdmin } }",
			null, Expected.QUERY, "adminScope", "history"),
		runs("a query of several fields", "query Q { a: adminScope { organizationAdmin } b: adminScope { relateAdmin } "
			+ "history(id: \"1___1\") { totalCount } }", null, Expected.QUERY, "adminScope", "history"),
		runs("a query and a mutation, the query named", QUERY_AND_MUTATION, "Read", Expected.QUERY, "adminScope"),
		runs("a query and a mutation, the mutation named", QUERY_AND_MUTATION, "Write", Expected.MUTATION,
			"dismissGlobalMessage"),
		runs("a mutation of one field",
			"mutation M($id: TopId!) { updateScriptFormula(inputs: [{topId: $id, disabled: true}]) { topId } }", null,
			Expected.MUTATION, "updateScriptFormula"),
		runs("a mutation's one field written twice, once through a fragment, is one field",
			"mutation M { dismissGlobalMessage(key: \"k\") ...F } fragment F on Mutation { dismissGlobalMessage(key: \"k\") }",
			null, Expected.MUTATION, "dismissGlobalMessage"),
		runs("a mutation's one field through a fragment defined before the operation",
			"fragment F on Mutation { dismissGlobalMessage(key: \"k\") } mutation M { ...F }", null, Expected.MUTATION,
			"dismissGlobalMessage"),
		runs("a mutation's one field beside __typename: introspection is not counted",
			"mutation M { __typename dismissGlobalMessage(key: \"k\") }", null, Expected.MUTATION, "__typename",
			"dismissGlobalMessage"),
		runs("a mutation's one field under an alias: named by its schema name, a spend-listed one",
			"mutation M($id: TopId!) { harmless: deleteRemoteObject(id: $id) }", null, Expected.MUTATION,
			"deleteRemoteObject"),
		runs("a mutation's one field under @include: counted, and it is the one field",
			"mutation M($go: Boolean!) { dismissGlobalMessage(key: \"k\") @include(if: $go) }", null, Expected.MUTATION,
			"dismissGlobalMessage"),
		runs("a query's fields under @skip are listed like any other",
			"query Q($s: Boolean!) { adminScope @skip(if: $s) { organizationAdmin } }", null, Expected.QUERY, "adminScope"),
		runs("a spend-listed field alone, through a fragment spread",
			"mutation M { ...F } fragment F on Mutation { deleteRemoteObject(id: \"1___1\") }", null, Expected.MUTATION,
			"deleteRemoteObject"),
		runs("a spend-listed field alone, through an inline fragment",
			"mutation M { ... on Mutation { deleteRemoteObject(id: \"1___1\") } }", null, Expected.MUTATION,
			"deleteRemoteObject"),
		runs("a spend-listed field alone, aliased inside a fragment",
			"mutation M { ...F } fragment F on Mutation { tidy: deleteRemoteObject(id: \"1___1\") }", null,
			Expected.MUTATION, "deleteRemoteObject"),
		// ---- what is refused ----
		refused("an empty document", "", null, Reason.PARSE_FAILED),
		refused("a document of whitespace only", " \n\t ", null, Reason.PARSE_FAILED),
		refused("a document of comments only", "# nothing here\n  # nor here\n", null, Reason.PARSE_FAILED),
		refused("text that does not parse", "query {", null, Reason.PARSE_FAILED),
		refused("no operation, a fragment only", "fragment F on Query { adminScope { organizationAdmin } }", null,
			Reason.NO_OPERATION_SELECTED),
		refused("two operations, none named", "query A { adminScope { organizationAdmin } } "
			+ "query B { adminScope { relateAdmin } }", null, Reason.NO_OPERATION_SELECTED),
		refused("a query and a mutation, none named", QUERY_AND_MUTATION, null, Reason.NO_OPERATION_SELECTED),
		refused("an operation name the document does not hold", "query A { adminScope { organizationAdmin } }", "B",
			Reason.NO_OPERATION_SELECTED),
		refused("a query and a mutation of one name, that name given: neither is picked",
			"query A { adminScope { organizationAdmin } } mutation A { dismissGlobalMessage(key: \"k\") }", "A",
			Reason.NO_OPERATION_SELECTED),
		refused("an operation name given for an anonymous operation", "{ adminScope { organizationAdmin } }", "A",
			Reason.NO_OPERATION_SELECTED),
		refused("a subscription", "subscription S { anything }", null, Reason.SUBSCRIPTION),
		refused("a mutation of two fields", "mutation M { dismissGlobalMessage(key: \"a\") "
			+ "updateScriptFormula(inputs: []) { topId } }", null, Reason.MUTATION_ROOT_FIELDS),
		refused("a mutation of one field twice under two aliases", "mutation M { a: dismissGlobalMessage(key: \"a\") "
			+ "b: dismissGlobalMessage(key: \"b\") }", null, Reason.MUTATION_ROOT_FIELDS),
		refused("a mutation's second field through a fragment spread", "mutation M { dismissGlobalMessage(key: \"a\") ...F } "
			+ "fragment F on Mutation { updateScriptFormula(inputs: []) { topId } }", null, Reason.MUTATION_ROOT_FIELDS),
		refused("a mutation's second field through an inline fragment", "mutation M { dismissGlobalMessage(key: \"a\") "
			+ "... on Mutation { other: dismissGlobalMessage(key: \"b\") } }", null, Reason.MUTATION_ROOT_FIELDS),
		refused("a mutation's second field under @skip: counted, since the text alone decides",
			"mutation M($s: Boolean!) { dismissGlobalMessage(key: \"a\") "
				+ "deleteRemoteObject(id: \"1___1\") @skip(if: $s) }", null, Reason.MUTATION_ROOT_FIELDS),
		refused("a spend-listed field hidden under an alias beside another field",
			"mutation M { dismissGlobalMessage(key: \"a\") dismissAll: deleteRemoteObject(id: \"1___1\") }", null,
			Reason.MUTATION_ROOT_FIELDS),
		refused("one response key over two schema names: two fields, whatever the engine would later say",
			"mutation M { a: dismissGlobalMessage(key: \"k\") a: deleteRemoteObject(id: \"1___1\") }", null,
			Reason.MUTATION_ROOT_FIELDS),
		refused("a mutation of __typename alone: nothing to run",
			"mutation M { __typename }", null, Reason.MUTATION_ROOT_FIELDS),
		refused("a mutation with no field, only a fragment cycle",
			"mutation M { ...F } fragment F on Mutation { ...F }", null, Reason.MUTATION_ROOT_FIELDS));

	private TenantGraphQlClassificationCases() {
	}

	private static Case runs(final String name, final String document, final @Nullable String operationName,
			final Expected expected, final String... rootFields) {
		return new Case(name, document, operationName == null ? List.of() : List.of(operationName), expected, List.of(),
			List.of(rootFields), expected == Expected.MUTATION ? Arrays.stream(rootFields)
				.filter(field -> !field.startsWith("__")).limit(1).toList() : List.of());
	}

	private static Case refused(final String name, final String document, final @Nullable String operationName,
			final Reason reason) {
		return new Case(name, document, operationName == null ? List.of() : List.of(operationName), Expected.REFUSED,
			List.of(reason), List.of(), List.of());
	}
}
