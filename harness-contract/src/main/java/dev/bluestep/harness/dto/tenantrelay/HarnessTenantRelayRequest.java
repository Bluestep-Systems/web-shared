package dev.bluestep.harness.dto.tenantrelay;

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

/**
 * The body of {@code POST /harness/tenant-relay/{tenantId}} (1.11.0): run one reviewed GraphQL document on the
 * path's tenant as the acting global user, seated through the tenant's own sign-in funnel, so every check the tenant
 * makes is made on that person. The tenant is the path's, never the body's.
 *
 * <p>No document text travels: the call names a document of the registry this artifact ships, by id and hash, and
 * web runs only a document it carries itself. The variables are checked by the GraphQL engine against that document's
 * own variable definitions ({@link HarnessRelayRefusalCode#INVALID_VARIABLES} otherwise). The audience is BlueStep
 * super users and reseller super users (their own reseller's tenants); the gateway has checked the caller's reach, the
 * document's tiers and its step-up class before the call, and web checks the tiers again
 * ({@link HarnessRelayRefusal#REASON_NOT_IN_TIERS}).</p>
 *
 * <p>Statuses, as the other harness operations: {@code 200} with a {@link HarnessTenantRelayAnswer} for a valid path
 * and a body that binds and validates, whatever came of the call; {@code 400} otherwise; {@code 404} for a call that
 * did not pass the harness's filters, and {@code 404 surface-not-served} from the negotiation filter when the
 * negotiated tag is older than 1.11.0 (as for every operation); {@code 503} when the effect is
 * unknown (a {@code WRITE} that failed after it may have written, or whose answer is over
 * {@link HarnessTenantRelayAnswer#MAX_DATA_BYTES}).</p>
 *
 * @param actor         who the call runs as: the global user web-global authenticated, with the role and reseller the
 *                      gateway's reach check held them to, which web records in its log line and grants nothing on
 * @param document      the document to run
 * @param variables     the document's variables, a JSON object of at most {@value #MAX_VARIABLES_BYTES} bytes
 *                      ({@link HarnessRelayJson#encodedSize}) whose keys are GraphQL names; empty for a document that
 *                      declares none. A {@code null} value is an explicit GraphQL {@code null}.
 * @param clientAddress the browser's address as the gateway saw it, an IPv4 or IPv6 literal (never a host name), so the
 *                      tenant's IP filter applies to the person as at sign-in; set only by the gateway
 * @param requestId     the gateway's id for the call, a lowercase UUID ({@link HarnessPaths#REQUEST_ID_PATTERN}), shared
 *                      by the gateway's log, web-global's audit row and web's log line; logged, never trusted
 *
 * @deprecated since harness-contract 1.12.0: the tenant relay's reviewed-document registry is replaced by
 *             {@code POST /harness/tenant-graphql/{tenantId}} ({@code HarnessTenantGraphQlRequest}), where the
 *             tenant's own permission checks are the guard (the relay model ruling of 2026-12-21). It stays until
 *             web-global no longer links it (web never served the 1.11.0 relay), then leaves in its own release.
 */
@Deprecated(since = "1.12.0", forRemoval = true)
@SuppressWarnings("removal") // its own deprecated siblings, which leave with it
public record HarnessTenantRelayRequest(
		@NotNull @Valid HarnessRepositoryActor actor,
		@NotNull @Valid HarnessRelayDocumentRef document,
		@NotNull Map<@NotNull @Pattern(regexp = VARIABLE_NAME_PATTERN) String, @Nullable Object> variables,
		@NotNull @Pattern(regexp = CLIENT_ADDRESS_PATTERN) String clientAddress,
		@NotNull @Pattern(regexp = HarnessPaths.REQUEST_ID_PATTERN) String requestId) {

	/** The largest variables object, as compact JSON in UTF-8: 64 KiB. */
	public static final int MAX_VARIABLES_BYTES = HarnessTenantGraphQlRequest.MAX_VARIABLES_BYTES;

	/** A GraphQL variable name, without its {@code $}. */
	public static final String VARIABLE_NAME_PATTERN = HarnessTenantGraphQlRequest.VARIABLE_NAME_PATTERN;

	/**
	 * An IPv4 literal in dotted decimal, or an IPv6 literal (it has a colon, so no resolver reads it as a host name),
	 * without a zone. The IPv6 half is a shape only: web parses the literal and answers {@code 400} for one it cannot.
	 */
	public static final String CLIENT_ADDRESS_PATTERN = HarnessTenantGraphQlRequest.CLIENT_ADDRESS_PATTERN;

	/**
	 * Requires every component, and copies the variables deeply so a request cannot change once built.
	 *
	 * @throws IllegalArgumentException when the variables hold anything that is not JSON, or nest deeper than
	 *                                  {@link HarnessRelayJson#MAX_DEPTH}
	 */
	public HarnessTenantRelayRequest {
		Objects.requireNonNull(actor, "actor");
		Objects.requireNonNull(document, "document");
		variables = HarnessRelayJson.copyObject(Objects.requireNonNull(variables, "variables"));
		Objects.requireNonNull(clientAddress, "clientAddress");
		Objects.requireNonNull(requestId, "requestId");
	}

	/**
	 * What a log line may carry: the document's id, how many variables there are and the request id. Never the
	 * variables' values (they can hold personal data or secret field values), the hash, the actor or the client address.
	 *
	 * @return the summary
	 */
	@Override
	public String toString() {
		return "HarnessTenantRelayRequest[document=" + document.id() + ", variables=" + variables.size()
			+ ", requestId=" + requestId + "]";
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
		return HarnessRelayJson.encodedSize(variables, MAX_VARIABLES_BYTES) <= MAX_VARIABLES_BYTES;
	}
}
