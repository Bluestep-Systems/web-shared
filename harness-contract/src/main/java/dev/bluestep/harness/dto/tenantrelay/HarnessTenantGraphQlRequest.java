package dev.bluestep.harness.dto.tenantrelay;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import dev.bluestep.harness.HarnessPaths;
import dev.bluestep.harness.dto.repositories.HarnessRepositoryActor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * The body of {@code POST /harness/tenant-graphql/{tenantId}} (1.12.0): run one GraphQL operation on the path's tenant,
 * against the tenant's own schema, as the acting global user, seated through the tenant's own sign-in funnel, so every
 * check the tenant makes is made on that person. The tenant is the path's, never the body's.
 *
 * <p>The document travels as text (Console's own; the tenant's permissions are the guard, ruling 2026-12-21). It holds
 * exactly the operation {@code operationName} names, or its only one, and any fragments it uses. web parses it and
 * refuses the call ({@code 400}) when it does not parse, when no single operation is selected, or when that operation
 * is not of {@code operationType}; a document that parses but does not validate against this web's schema answers
 * {@link HarnessRelayOutcome#DOCUMENT_INVALID} (a tenant on an older web, typically). The variables are checked by the
 * GraphQL engine against the operation's own variable definitions ({@link HarnessRelayRefusalCode#INVALID_VARIABLES}
 * otherwise).</p>
 *
 * <p>The audience is BlueStep super users and reseller super users (their own reseller's tenants). web-global has
 * checked the caller's reach and, for a mutation, the step-up, both from its own parse of the document, before the
 * call.</p>
 *
 * <p>Statuses, as the other harness operations: {@code 200} with a {@link HarnessTenantRelayAnswer} for a valid path
 * and a body that binds and validates, whatever came of the call; {@code 400} otherwise; {@code 404} for a call that
 * did not pass the harness's filters, and {@code 404 surface-not-served} from the negotiation filter when the
 * negotiated tag is older than 1.12.0; {@code 503} when the effect is unknown (a mutation that failed after it may have
 * written, or whose answer is over {@link HarnessTenantRelayAnswer#MAX_DATA_BYTES}).</p>
 *
 * @param actor         who the call runs as: the global user web-global authenticated, with the role and reseller its
 *                      reach check held them to, which web records in its log line and grants nothing on
 * @param origin        where the call came from, stamped by web-global itself
 * @param operationType the type of the operation web-global's parse selected
 * @param query         the document's text, at most {@value #MAX_QUERY_BYTES} bytes in UTF-8, never logged
 * @param operationName the operation to run, a GraphQL name; empty when the document holds one operation and the
 *                      caller named none
 * @param variables     the operation's variables, a JSON object of at most
 *                      {@value #MAX_VARIABLES_BYTES} bytes ({@link HarnessRelayJson#encodedSize})
 *                      whose keys are GraphQL names; empty for an operation that declares none. A {@code null} value is
 *                      an explicit GraphQL {@code null}.
 * @param clientAddress the browser's address as the gateway saw it, an IPv4 or IPv6 literal (never a host name), so the
 *                      tenant's IP filter applies to the person as at sign-in; set only by the gateway
 * @param requestId     the gateway's id for the call, a lowercase UUID ({@link HarnessPaths#REQUEST_ID_PATTERN}), shared
 *                      by the gateway's log, web-global's audit row and web's log line; logged, never trusted
 */
public record HarnessTenantGraphQlRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull HarnessCallOrigin origin,
		@NotNull HarnessGraphQlOperationType operationType,
		@NotNull String query,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = NAME_PATTERN) String> operationName,
		@NotNull Map<@NotNull @Pattern(regexp = VARIABLE_NAME_PATTERN) String,
			@Nullable Object> variables,
		@NotNull @Pattern(regexp = CLIENT_ADDRESS_PATTERN) String clientAddress,
		@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String requestId) {

	/** The largest document text, in UTF-8: 64 KiB. */
	public static final int MAX_QUERY_BYTES = 64 * 1024;

	/** The largest variables object, as compact JSON in UTF-8: 64 KiB. */
	public static final int MAX_VARIABLES_BYTES = 64 * 1024;

	/** A GraphQL variable name, without its {@code $}. */
	public static final String VARIABLE_NAME_PATTERN = "^[_A-Za-z][_0-9A-Za-z]{0,63}$";

	/**
	 * An IPv4 literal in dotted decimal, or an IPv6 literal (it has a colon, so no resolver reads it as a host name),
	 * without a zone. The IPv6 half is a shape only: web parses the literal and answers {@code 400} for one it cannot.
	 */
	public static final String CLIENT_ADDRESS_PATTERN =
		"^((25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])(\\.(25[0-5]|2[0-4][0-9]|1[0-9]{2}|[1-9]?[0-9])){3}"
			+ "|(?=[0-9A-Fa-f:.]*:)[0-9A-Fa-f:.]{2,45})$";

	/** A GraphQL name, as an operation is named: at most 128 characters. */
	public static final String NAME_PATTERN = "^[_A-Za-z][_0-9A-Za-z]{0,127}$";

	/**
	 * Requires every component, and copies the operation name and the variables deeply so a request cannot change once
	 * built.
	 *
	 * @throws IllegalArgumentException when the variables hold anything that is not JSON, or nest deeper than
	 *                                  {@link HarnessRelayJson#MAX_DEPTH}
	 */
	public HarnessTenantGraphQlRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(origin, "origin");
		Objects.requireNonNull(operationType, "operationType");
		Objects.requireNonNull(query, "query");
		operationName = List.copyOf(Objects.requireNonNull(operationName, "operationName"));
		variables = HarnessRelayJson.copyObject(Objects.requireNonNull(variables, "variables"));
		Objects.requireNonNull(clientAddress, "clientAddress");
		Objects.requireNonNull(requestId, "requestId");
	}

	/**
	 * What a log line may carry: the origin, the operation's type and name, how many variables there are and the request
	 * id. Never the document's text or the variables' values (they can hold personal data or secret field values), the
	 * actor or the client address.
	 *
	 * @return the summary
	 */
	@Override
	public String toString() {
		return "HarnessTenantGraphQlRequest[origin=" + origin + ", " + operationType + " "
			+ (operationName.isEmpty() ? "(unnamed)" : operationName.getFirst()) + ", variables=" + variables.size()
			+ ", requestId=" + requestId + "]";
	}

	/**
	 * Whether the document's text is there and fits {@link #MAX_QUERY_BYTES}.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it fits
	 */
	@JsonIgnore
	@AssertTrue(message = "the document is 1 byte to 64 KiB of UTF-8")
	public boolean isQueryWithinCap() {
		return !query.isBlank() && query.getBytes(StandardCharsets.UTF_8).length <= MAX_QUERY_BYTES;
	}

	/**
	 * Whether the variables fit {@link #MAX_VARIABLES_BYTES}.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they fit
	 */
	@JsonIgnore
	@AssertTrue(message = "the variables are at most 64 KiB of JSON")
	public boolean isVariablesWithinCap() {
		return HarnessRelayJson.encodedSize(variables, MAX_VARIABLES_BYTES)
			<= MAX_VARIABLES_BYTES;
	}
}
