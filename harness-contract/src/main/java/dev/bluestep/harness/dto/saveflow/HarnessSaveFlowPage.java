package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST /harness/save-flow/{tenantId}/histories} (1.4.0): one page of the tenant's save
 * histories, newest first (web's {@code SaveFlowConnection}). {@code 200} for a valid id and body, including for an
 * absent tenant or unit; {@code Cache-Control: no-store}.
 *
 * <p>State and content agree: only {@code FOUND} has edges, a next page or an end cursor; {@code hasNextPage} needs
 * the end cursor that resumes it.</p>
 *
 * @param tenant      the tenant asked about, {@code U<number>}
 * @param state       what web found; {@code NOT_FOUND} when the unit named is not the tenant's. UNKNOWN only as a
 *                    reader's binding of a newer one
 * @param edges       this page's histories, newest first, each with its cursor
 * @param hasNextPage whether more histories follow this page
 * @param endCursor   at most one element, the last edge's cursor; empty when the page is empty
 */
public record HarnessSaveFlowPage(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessSaveFlowReadState state,
		@NotNull List<@Valid @NotNull HarnessSaveFlowEdge> edges,
		boolean hasNextPage,
		@NotNull @Size(max = 1) List<@NotBlank String> endCursor) {

	/** Requires every component, and copies the lists so an answer cannot change once built. */
	public HarnessSaveFlowPage {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		edges = List.copyOf(Objects.requireNonNull(edges, "edges"));
		endCursor = List.copyOf(Objects.requireNonNull(endCursor, "endCursor"));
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
			case FOUND -> endCursor.size() == (edges.isEmpty() ? 0 : 1) && (!hasNextPage || !endCursor.isEmpty());
			case TENANT_ABSENT, NOT_FOUND -> edges.isEmpty() && !hasNextPage && endCursor.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
