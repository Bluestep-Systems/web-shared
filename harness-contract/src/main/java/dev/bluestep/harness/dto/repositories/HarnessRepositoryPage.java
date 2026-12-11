package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST /harness/repositories/{tenantId}/list}: one page of one kind's repositories. {@code 200}
 * for a valid id and body, whatever web found; {@code 400} for an id that is not {@code U<number>} or a body that does
 * not bind or validate (a {@code first} over {@value HarnessRepositoryListRequest#MAX_FIRST} among them);
 * {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: only {@code FOUND} has items, a total or a next cursor; it has at most
 * {@value HarnessRepositoryListRequest#MAX_FIRST} items, and no more than the total. States sent: {@code FOUND},
 * {@code TENANT_ABSENT}, {@code FORGE_UNAVAILABLE}, {@code CURSOR_INVALID}.</p>
 *
 * @param tenant     the tenant asked about, {@code U<number>}
 * @param state      what web found; UNKNOWN only as a reader's binding of a newer one
 * @param items      this page's rows, in the list's order
 * @param total      every row of the kind matching the search, on every page
 * @param nextCursor at most one element, the cursor of the next page; empty on the last
 */
public record HarnessRepositoryPage(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRepositoryReadState state,
		@NotNull @Size(max = HarnessRepositoryListRequest.MAX_FIRST) List<@Valid @NotNull HarnessRepository> items,
		@PositiveOrZero int total,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.CURSOR_PATTERN) String> nextCursor) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessRepositoryPage {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		items = List.copyOf(Objects.requireNonNull(items, "items"));
		nextCursor = List.copyOf(Objects.requireNonNull(nextCursor, "nextCursor"));
	}

	/**
	 * An answer with no rows, for a state that carries none.
	 *
	 * @param tenant the tenant asked about
	 * @param state  the state
	 * @return the answer
	 */
	public static HarnessRepositoryPage without(String tenant, HarnessRepositoryReadState state) {
		return new HarnessRepositoryPage(tenant, state, List.of(), 0, List.of());
	}

	/**
	 * Whether the content agrees with the state ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the page's content must agree with its state")
	public boolean isContentConsistentWithState() {
		return switch (state) {
			case FOUND -> items.size() <= total && (nextCursor.isEmpty() || !items.isEmpty());
			case TENANT_ABSENT, NOT_FOUND, FORGE_UNAVAILABLE, CURSOR_INVALID ->
				items.isEmpty() && total == 0 && nextCursor.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
