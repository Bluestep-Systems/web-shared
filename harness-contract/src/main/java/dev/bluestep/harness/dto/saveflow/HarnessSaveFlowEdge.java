package dev.bluestep.harness.dto.saveflow;

import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * One history of a page, and the cursor that resumes paging after it (web's {@code SaveFlowConnection.Edge}).
 *
 * @param cursor where a page asked for {@code after} it starts; opaque, issued by web
 * @param node   the history
 */
public record HarnessSaveFlowEdge(@NotBlank String cursor, @NotNull @Valid HarnessSaveFlowHistory node) {

	/** Requires both. */
	public HarnessSaveFlowEdge {
		Objects.requireNonNull(cursor, "cursor");
		Objects.requireNonNull(node, "node");
	}
}
