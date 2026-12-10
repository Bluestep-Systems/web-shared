package dev.bluestep.harness.dto.saveflow;

import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * The limits a unit holds a save to (web's {@code SaveFlowConfig.Control}, {@code saveFlow.control}). Each limit
 * inherits on its own: an empty one is "not set here", and the nearest unit above that sets it applies (no limit when
 * none does). So a control with no limit set says the same as no control at all.
 *
 * <p>The limits must be at least 1 only as the body of a set request ({@link HarnessSaveFlowConfig.Write}); a read
 * answer is held to its shape.</p>
 *
 * @param maxNewEntries    at most one element, the most entries formulas may create in one save (entries the caller
 *                         creates never count)
 * @param maxChainDepth    at most one element, the deepest an entry may sit in a chain of entries formulas brought in
 * @param formulaTimeoutMs at most one element, the longest a BSJS formula may run in a save, in milliseconds
 *                         (RelateScript formulas are not covered)
 */
public record HarnessSaveFlowControl(
		@NotNull @Size(max = 1) List<@NotNull @Positive(groups = HarnessSaveFlowConfig.Write.class) Integer> maxNewEntries,
		@NotNull @Size(max = 1) List<@NotNull @Positive(groups = HarnessSaveFlowConfig.Write.class) Integer> maxChainDepth,
		@NotNull @Size(max = 1) List<@NotNull @Positive(groups = HarnessSaveFlowConfig.Write.class) Integer> formulaTimeoutMs) {

	/** A control with no limit set. */
	public static final HarnessSaveFlowControl NONE = new HarnessSaveFlowControl(List.of(), List.of(), List.of());

	/** Requires every component, and copies the lists so a control cannot change once built. */
	public HarnessSaveFlowControl {
		maxNewEntries = List.copyOf(Objects.requireNonNull(maxNewEntries, "maxNewEntries"));
		maxChainDepth = List.copyOf(Objects.requireNonNull(maxChainDepth, "maxChainDepth"));
		formulaTimeoutMs = List.copyOf(Objects.requireNonNull(formulaTimeoutMs, "formulaTimeoutMs"));
	}
}
