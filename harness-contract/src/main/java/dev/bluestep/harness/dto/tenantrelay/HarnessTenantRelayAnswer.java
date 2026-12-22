package dev.bluestep.harness.dto.tenantrelay;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * web's answer to {@code POST /harness/tenant-graphql/{tenantId}} (1.12.0) and to the deprecated
 * {@code POST /harness/tenant-relay/{tenantId}} (1.11.0), with {@code 200} and {@code Cache-Control: no-store}.
 *
 * <p>Outcome and content agree: {@link HarnessRelayOutcome#ANSWERED} carries the data (the GraphQL result's
 * {@code data}, a JSON object of at most {@value #MAX_DATA_BYTES} bytes) and a refusal per field that failed, if any;
 * {@link HarnessRelayOutcome#REFUSED} carries at least one refusal and no data; every other outcome carries
 * nothing.</p>
 *
 * <p>The data is the tenant's, under the tenant's names, exactly as the document selected it. The gateway passes it to
 * Console as the tenant's own GraphQL answer (1.12.0), typed in Console against the tenant's schema; it never becomes
 * a value of the gateway's own schema.</p>
 *
 * @param tenant   the tenant asked about, {@code U<number>}: the path's tenant
 * @param outcome  what came of the call; {@link HarnessRelayOutcome#UNKNOWN} only as a reader's binding of a newer one
 * @param data     one element with {@link HarnessRelayOutcome#ANSWERED}: the result's {@code data}; empty otherwise
 * @param refusals at most {@value #MAX_REFUSALS}: one or more with {@link HarnessRelayOutcome#REFUSED}, any number with
 *                 {@link HarnessRelayOutcome#ANSWERED} (the fields that failed, each with its path), none otherwise
 */
public record HarnessTenantRelayAnswer(
		@NotNull @Pattern(regexp = HarnessPaths.TENANT_ID_PATTERN) String tenant,
		@NotNull HarnessRelayOutcome outcome,
		@NotNull @Size(max = 1) List<@NotNull Map<@NotNull String, @Nullable Object>> data,
		@NotNull @Size(max = MAX_REFUSALS) List<@Valid @NotNull HarnessRelayRefusal> refusals) {

	/** The largest data object, as compact JSON in UTF-8: 1 MiB. */
	public static final int MAX_DATA_BYTES = 1024 * 1024;

	/** The most refusals one answer carries; web keeps the first ones in the result's order. */
	public static final int MAX_REFUSALS = 50;

	/**
	 * Requires every component, and copies the data deeply and the refusals so an answer cannot change once built.
	 *
	 * @throws IllegalArgumentException when the data holds anything that is not JSON, or nests deeper than
	 *                                  {@link HarnessRelayJson#MAX_DEPTH}
	 */
	public HarnessTenantRelayAnswer {
		Objects.requireNonNull(tenant, "tenant");
		Objects.requireNonNull(outcome, "outcome");
		data = Objects.requireNonNull(data, "data").stream().map(HarnessRelayJson::copyObject).toList();
		refusals = List.copyOf(Objects.requireNonNull(refusals, "refusals"));
	}

	/**
	 * Data answered.
	 *
	 * @param tenant   the tenant
	 * @param data     the result's data
	 * @param refusals the fields that failed, if any
	 * @return the answer
	 */
	public static HarnessTenantRelayAnswer answered(String tenant, Map<String, ? extends @Nullable Object> data,
			List<HarnessRelayRefusal> refusals) {
		return new HarnessTenantRelayAnswer(tenant, HarnessRelayOutcome.ANSWERED, List.of(HarnessRelayJson.copyObject(data)),
			refusals);
	}

	/**
	 * Refused as a whole.
	 *
	 * @param tenant   the tenant
	 * @param refusals why, at least one
	 * @return the answer
	 */
	public static HarnessTenantRelayAnswer refused(String tenant, List<HarnessRelayRefusal> refusals) {
		return new HarnessTenantRelayAnswer(tenant, HarnessRelayOutcome.REFUSED, List.of(), refusals);
	}

	/**
	 * An outcome that carries nothing: {@link HarnessRelayOutcome#NOT_SEATED}, {@link HarnessRelayOutcome#DOCUMENT_UNKNOWN},
	 * {@link HarnessRelayOutcome#DOCUMENT_INVALID} or {@link HarnessRelayOutcome#TENANT_ABSENT}.
	 *
	 * @param tenant  the tenant
	 * @param outcome the outcome
	 * @return the answer
	 */
	public static HarnessTenantRelayAnswer bare(String tenant, HarnessRelayOutcome outcome) {
		return new HarnessTenantRelayAnswer(tenant, outcome, List.of(), List.of());
	}

	/**
	 * What a log line may carry: the outcome and how many data objects and refusals there are. Never the data (the
	 * tenant's records) or a refusal's message.
	 *
	 * @return the summary
	 */
	@Override
	public String toString() {
		return "HarnessTenantRelayAnswer[outcome=" + outcome + ", data=" + data.size() + ", refusals=" + refusals.size()
			+ "]";
	}

	/**
	 * Whether the data fits {@link #MAX_DATA_BYTES}.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it fits
	 */
	@JsonIgnore
	@AssertTrue(message = "the data is at most 1 MiB of JSON")
	public boolean isDataWithinCap() {
		return data.stream().allMatch(object -> HarnessRelayJson.encodedSize(object, MAX_DATA_BYTES) <= MAX_DATA_BYTES);
	}

	/**
	 * Whether the content agrees with the outcome ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the answer's content must agree with its outcome")
	public boolean isContentConsistentWithOutcome() {
		return switch (outcome) {
			case ANSWERED -> data.size() == 1;
			case REFUSED -> data.isEmpty() && !refusals.isEmpty();
			case NOT_SEATED, DOCUMENT_UNKNOWN, DOCUMENT_INVALID, TENANT_ABSENT -> data.isEmpty() && refusals.isEmpty();
			case UNKNOWN -> true;
		};
	}
}
