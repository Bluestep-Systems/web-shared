package dev.bluestep.global.dto.aitenantconfig;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.OptionalLong;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonInclude;

import dev.bluestep.global.dto.ai.BudgetSchedule;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * Create/update payload for an ai_tenant_config row. {@code unitId}, {@code userId} and
 * {@code flag} may be empty — an empty value acts as a wildcard against that dimension
 * (e.g. empty flag = applies to all flags for the tenant).
 *
 * <h2>The four dimensions, and why they are ordered</h2>
 *
 * <p>A scope is {@code (tenantId, unitId, userId, flag)}, and the three optional ones are
 * resolved most-specific-first in that order: unit beats user beats flag. That order is not
 * alphabetical and it is not arbitrary — it is the containment order of the things being
 * budgeted. A unit is a set of users; a user makes calls under many flags. So a limit set on
 * the narrower container has to win over one set on the wider, or provisioning a tenant-wide
 * flag budget would silently override the per-user cap somebody set deliberately.</p>
 *
 * <p>{@code userId} is the same identifier {@code AiPreflightRequest.userId} carries and
 * {@code ai_usage_metadata.user_id} has always recorded, so a per-user budget sums the rows that
 * were already there — this dimension adds a place to configure a limit, not a new thing to
 * measure.</p>
 *
 * <p>{@code budgetSchedule} and {@code utcOffsetMinutes} are optional on the wire;
 * absent values default to {@link BudgetSchedule#LIFETIME} and {@code 0} in the
 * service layer. {@code utcOffsetMinutes} is bounded by {@link java.time.ZoneOffset}'s
 * valid range ({@code -1080 .. 1080}).</p>
 *
 * <p>{@code maxSpendMicros} (cost ceiling in micro-USD over the window) is optional: omit it
 * to provision an <em>uncapped</em> scope — usage is still recorded and metered, just not
 * gated on spend. When present it must be positive. {@code maxIterations} is the per-turn loop
 * guard and is always required.</p>
 *
 * <p>{@code maxTokens} (6.60.0) is the most output tokens one model request in the scope may ask
 * for. Omit it and the scope takes the nearest wider scope row's ceiling, or the caller's own
 * default when no wider row sets one; when present it must be positive (there is no upper bound). It is appended after {@code enabled} and written only when present, so a request
 * without it is byte-identical to one from any earlier release. Like {@code maxSpendMicros}, an
 * upsert that omits it clears it: the request replaces the scope's limits whole.</p>
 */
public record AiTenantConfigRequest(
		@NotBlank String tenantId,
		@Nullable String unitId,
		@Nullable String userId,
		@Nullable String flag,
		@Positive @Nullable Long maxSpendMicros,
		@NotNull @Positive Integer maxIterations,
		@Nullable BudgetSchedule budgetSchedule,
		@Min(-1080) @Max(1080) @Nullable Integer utcOffsetMinutes,
		@Nullable Boolean enabled,
		@JsonInclude(JsonInclude.Include.NON_NULL) @Positive @Nullable Integer maxTokens
) {

	/**
	 * A request that names no {@code maxTokens}, as every caller before 6.60.0 wrote one: the scope
	 * sets no output ceiling of its own.
	 *
	 * @deprecated since 6.60.0; use the canonical constructor and pass {@code maxTokens}.
	 */
	@Deprecated(since = "6.60.0")
	public AiTenantConfigRequest(final String tenantId, final @Nullable String unitId,
			final @Nullable String userId, final @Nullable String flag, final @Nullable Long maxSpendMicros,
			final Integer maxIterations, final @Nullable BudgetSchedule budgetSchedule,
			final @Nullable Integer utcOffsetMinutes, final @Nullable Boolean enabled) {
		this(tenantId, unitId, userId, flag, maxSpendMicros, maxIterations, budgetSchedule, utcOffsetMinutes,
				enabled, null);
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

	/** {@link #budgetSchedule}, as an {@code Optional}. */
	public Optional<BudgetSchedule> optBudgetSchedule() {
		return Optional.ofNullable(budgetSchedule);
	}

	/** {@link #utcOffsetMinutes}, as an {@code OptionalInt}. */
	public OptionalInt optUtcOffsetMinutes() {
		return utcOffsetMinutes == null ? OptionalInt.empty() : OptionalInt.of(utcOffsetMinutes);
	}

	/** {@link #enabled}, as an {@code Optional}. */
	public Optional<Boolean> optEnabled() {
		return Optional.ofNullable(enabled);
	}

	/** {@link #maxTokens}, as an {@code OptionalInt}: empty when the scope sets no ceiling of its own. */
	public OptionalInt optMaxTokens() {
		return maxTokens == null ? OptionalInt.empty() : OptionalInt.of(maxTokens);
	}
}
