package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/repositories/{tenantId}/list}: one page of one kind's repositories, sorted by what
 * the record calls each, else its name, case-insensitively. A read (POST for its typed body), so no acting user. The
 * tenant is the path's, never the body's.
 *
 * <p>{@code first} is capped at {@value #MAX_FIRST} on both sides: the gateway clamps Console's argument to it, and web
 * refuses a body asking for more ({@code 400}), never serving a longer page.</p>
 *
 * @param kind   the kind to list; never UNKNOWN in a request
 * @param search at most one element, plain text matched case-insensitively against the name, the record's name and
 *               its context ({@link HarnessRepositoryRules#SEARCH_PATTERN}; web escapes {@code %} and {@code _}
 *               before any SQL {@code LIKE}); empty for every row
 * @param first  at most one element, the page size from 1 to {@value #MAX_FIRST}; empty for {@value #DEFAULT_FIRST}
 * @param after  at most one element, a cursor web issued for the same tenant, kind and search, to resume after;
 *               empty to start at the first row. Untrusted: web honours it only for what it was issued for
 *               ({@code CURSOR_INVALID} otherwise)
 */
public record HarnessRepositoryListRequest(
		@NotNull HarnessRepositoryKind kind,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.SEARCH_PATTERN) String> search,
		@NotNull @Size(max = 1) List<@NotNull @Min(1) @Max(MAX_FIRST) Integer> first,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.CURSOR_PATTERN) String> after) {

	/** The page size when the request names none (Console's default). */
	public static final int DEFAULT_FIRST = 50;

	/** The largest page, on both sides. */
	public static final int MAX_FIRST = 100;

	/** Requires every component, and copies the lists so a request cannot change once built. */
	public HarnessRepositoryListRequest {
		Objects.requireNonNull(kind, "kind");
		search = List.copyOf(Objects.requireNonNull(search, "search"));
		first = List.copyOf(Objects.requireNonNull(first, "first"));
		after = List.copyOf(Objects.requireNonNull(after, "after"));
	}

	/**
	 * The first page of a kind, unsearched, at the default size.
	 *
	 * @param kind the kind
	 * @return the request
	 */
	public static HarnessRepositoryListRequest firstPage(HarnessRepositoryKind kind) {
		return new HarnessRepositoryListRequest(kind, List.of(), List.of(), List.of());
	}

	/**
	 * The page size web serves.
	 *
	 * @return {@code first}, else {@value #DEFAULT_FIRST}
	 */
	public int pageSize() {
		return first.isEmpty() ? DEFAULT_FIRST : first.getFirst();
	}

	/**
	 * No kind this contract does not know: UNKNOWN is a reader's binding of a newer web's, never something to ask for.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the kind is known
	 */
	@JsonIgnore
	@AssertTrue(message = "the kind is one this contract knows")
	public boolean isKindKnown() {
		return kind != HarnessRepositoryKind.UNKNOWN;
	}
}
