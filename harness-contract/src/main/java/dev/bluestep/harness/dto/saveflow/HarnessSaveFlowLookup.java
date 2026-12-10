package dev.bluestep.harness.dto.saveflow;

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
 * web's answer to {@code GET /harness/save-flow/{tenantId}/history?id=<uuid>} (1.4.0): one save history, events
 * included, unredacted. {@code 200} for a valid tenant id and history id, including for an absent tenant or history
 * ({@code TENANT_ABSENT}, {@code NOT_FOUND}: a 404 means an unavailable route); {@code 400} for an id that is not a
 * uuid; {@code Cache-Control: no-store}.
 *
 * @param tenant  the tenant asked about, {@code U<number>}
 * @param state   what web found; UNKNOWN only as a reader's binding of a newer one
 * @param history one element, the history, when {@code FOUND}; empty otherwise
 */
public record HarnessSaveFlowLookup(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessSaveFlowReadState state,
		@NotNull @Size(max = 1) List<@Valid @NotNull HarnessSaveFlowHistory> history) {

	/** Requires every component, and copies the list so an answer cannot change once built. */
	public HarnessSaveFlowLookup {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(state, "state");
		history = List.copyOf(Objects.requireNonNull(history, "history"));
	}

	/**
	 * The history was found.
	 *
	 * @param tenant  the tenant
	 * @param history the history
	 * @return the answer
	 */
	public static HarnessSaveFlowLookup found(String tenant, HarnessSaveFlowHistory history) {
		return new HarnessSaveFlowLookup(tenant, HarnessSaveFlowReadState.FOUND, List.of(history));
	}

	/**
	 * Nothing to show: the tenant or the history is not here.
	 *
	 * @param tenant the tenant
	 * @param state  {@code TENANT_ABSENT} or {@code NOT_FOUND}
	 * @return the answer
	 */
	public static HarnessSaveFlowLookup missing(String tenant, HarnessSaveFlowReadState state) {
		return new HarnessSaveFlowLookup(tenant, state, List.of());
	}

	/**
	 * A history only with {@code FOUND} ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the history agrees with the state
	 */
	@JsonIgnore
	@AssertTrue(message = "a history only when FOUND")
	public boolean isHistoryConsistentWithState() {
		return switch (state) {
			case FOUND -> history.size() == 1;
			case TENANT_ABSENT, NOT_FOUND -> history.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
