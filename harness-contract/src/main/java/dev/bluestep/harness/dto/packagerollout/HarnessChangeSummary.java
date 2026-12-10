package dev.bluestep.harness.dto.packagerollout;

import jakarta.validation.constraints.PositiveOrZero;

/**
 * What a tested plan would do, as counts: the figures a plan's result records.
 *
 * @param created how many objects it would create
 * @param updated how many it would update
 * @param adopted how many existing objects it would adopt
 */
public record HarnessChangeSummary(@PositiveOrZero long created, @PositiveOrZero long updated,
		@PositiveOrZero long adopted) {
}
