package dev.bluestep.global.dto.aitenantconfig;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.ai.BudgetSchedule;

/**
 * Read model for an ai_tenant_config row. Empty {@code unitId}/{@code userId}/{@code flag}
 * are wildcards against that dimension; an empty {@code maxSpendMicros} means the
 * scope is uncapped (metered but not gated on spend). An empty {@code maxTokens} (6.60.0) means
 * the scope sets no output ceiling of its own (a preflight takes the nearest wider scope row's, or
 * the caller's default); it is written only when present, so a row
 * without one reads back in the bytes every earlier release served.
 *
 * <p>See {@link AiTenantConfigRequest} for why the optional dimensions resolve unit-before-
 * user-before-flag.</p>
 */
public record AiTenantConfigResponse(
		Long id,
		String tenantId,
		@Nullable String unitId,
		@Nullable String userId,
		@Nullable String flag,
		@Nullable Long maxSpendMicros,
		Integer maxIterations,
		BudgetSchedule budgetSchedule,
		int utcOffsetMinutes,
		boolean enabled,
		OffsetDateTime createdAt,
		OffsetDateTime updatedAt,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Nullable Integer maxTokens
) {

	/** A row read before 6.60.0, which carried no {@code maxTokens}. */
	public AiTenantConfigResponse(final Long id, final String tenantId, final @Nullable String unitId,
			final @Nullable String userId, final @Nullable String flag, final @Nullable Long maxSpendMicros,
			final Integer maxIterations, final BudgetSchedule budgetSchedule, final int utcOffsetMinutes,
			final boolean enabled, final OffsetDateTime createdAt, final OffsetDateTime updatedAt) {
		this(id, tenantId, unitId, userId, flag, maxSpendMicros, maxIterations, budgetSchedule, utcOffsetMinutes,
				enabled, createdAt, updatedAt, null);
	}

	/** {@link #unitId}, as an {@code Optional}. */
	public Optional<String> optUnitId() {
		return Optional.ofNullable(unitId);
	}

	/** {@link #userId}, as an {@code Optional}. */
	public Optional<String> optUserId() {
		return Optional.ofNullable(userId);
	}

	/** {@link #flag}, as an {@code Optional}. */
	public Optional<String> optFlag() {
		return Optional.ofNullable(flag);
	}

	/** {@link #maxSpendMicros}, as an {@code OptionalLong}. */
	public OptionalLong optMaxSpendMicros() {
		return maxSpendMicros == null ? OptionalLong.empty() : OptionalLong.of(maxSpendMicros);
	}

	/** {@link #maxTokens}, as an {@code OptionalInt}: empty when the scope sets no ceiling of its own. */
	public OptionalInt optMaxTokens() {
		return maxTokens == null ? OptionalInt.empty() : OptionalInt.of(maxTokens);
	}
}
