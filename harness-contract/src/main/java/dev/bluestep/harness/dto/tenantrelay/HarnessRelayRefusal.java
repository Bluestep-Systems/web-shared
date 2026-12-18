package dev.bluestep.harness.dto.tenantrelay;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * One refusal in a relay answer: a GraphQL error of the document's execution, reduced to what the gateway maps.
 * Nothing on it names another tenant's data or carries an id (web's rule for every refusal), and the tenant's message
 * travels only for the codes whose messages are written for people.
 *
 * @param code           the reason, for the gateway to branch on; {@link HarnessRelayRefusalCode#UNKNOWN} only as a
 *                       reader's binding of a newer one
 * @param reason         at most one element: the tenant's {@code extensions.reason} (or the session refusal's
 *                       {@code reason} for {@link HarnessRelayRefusalCode#UNAUTHENTICATED}), upper snake case
 * @param path           the error's {@code path}: field names and list indexes from the operation's root to the field
 *                       that failed, at most {@value #MAX_PATH_SEGMENTS} segments; empty for an error of the whole
 *                       operation
 * @param currentVersion at most one element, with {@link HarnessRelayRefusalCode#CONCURRENT_MODIFICATION} only: the
 *                       object's version now, when the tenant learned it
 * @param message        at most one element: the tenant's message, one line of plain text, only for
 *                       {@link HarnessRelayRefusalCode#PRECONDITION}, {@link HarnessRelayRefusalCode#PUBLISH_REFUSED},
 *                       {@link HarnessRelayRefusalCode#CONVERSION_LOSES_DATA}, {@link HarnessRelayRefusalCode#RESTORE_REFUSED}
 *                       and {@link HarnessRelayRefusalCode#RESTORE_CONFLICT}; never for any other code
 */
public record HarnessRelayRefusal(
		@NotNull HarnessRelayRefusalCode code,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = REASON_PATTERN) String> reason,
		@NotNull @Size(max = MAX_PATH_SEGMENTS) List<@NotNull @Pattern(regexp = PATH_SEGMENT_PATTERN) String> path,
		@NotNull @Size(max = 1) List<@NotNull Integer> currentVersion,
		@NotNull @Size(max = 1) List<@NotNull @Size(max = MAX_MESSAGE_LENGTH) @Pattern(regexp = MESSAGE_PATTERN) String> message) {

	/** A reason: upper snake case, as web's reasons are spelled. */
	public static final String REASON_PATTERN = "^[A-Z][A-Z0-9_]{0,63}$";

	/** A path segment: a GraphQL name (a field or its alias) or a list index without leading zeros. */
	public static final String PATH_SEGMENT_PATTERN = "^([_A-Za-z][_0-9A-Za-z]{0,127}|0|[1-9][0-9]{0,8})$";

	/** The most segments a path carries. */
	public static final int MAX_PATH_SEGMENTS = 32;

	/** The longest message. */
	public static final int MAX_MESSAGE_LENGTH = 500;

	/** One line: no control character, DEL, or line or paragraph separator. */
	public static final String MESSAGE_PATTERN = "(?s)^[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]*$";

	/**
	 * The reason web gives with {@link HarnessRelayRefusalCode#FORBIDDEN} when it refuses a call whose actor's role is
	 * not among the document's tiers ({@code dev.bluestep.harness.relay.HarnessRelayDocument#tiers()}): the gateway
	 * should never send one, so this is web's second check, not the gate.
	 */
	public static final String REASON_NOT_IN_TIERS = "NOT_IN_TIERS";

	/** Requires every component, and copies the lists so a refusal cannot change once built. */
	public HarnessRelayRefusal {
		Objects.requireNonNull(code, "code");
		reason = List.copyOf(Objects.requireNonNull(reason, "reason"));
		path = List.copyOf(Objects.requireNonNull(path, "path"));
		currentVersion = List.copyOf(Objects.requireNonNull(currentVersion, "currentVersion"));
		message = List.copyOf(Objects.requireNonNull(message, "message"));
	}

	/**
	 * A refusal of the whole operation with nothing but its code.
	 *
	 * @param code the reason
	 * @return the refusal
	 */
	public static HarnessRelayRefusal of(HarnessRelayRefusalCode code) {
		return new HarnessRelayRefusal(code, List.of(), List.of(), List.of(), List.of());
	}

	/**
	 * Whether the parts agree with the code: a version only for a stale write, a message only for a code whose message
	 * is written for people ({@code UNKNOWN} is a reader's binding and is held to nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether they agree
	 */
	@JsonIgnore
	@AssertTrue(message = "a version only for a stale write, a message only where it is written for people")
	public boolean isConsistentWithCode() {
		if (code == HarnessRelayRefusalCode.UNKNOWN) {
			return true;
		}
		boolean versionAllowed = code == HarnessRelayRefusalCode.CONCURRENT_MODIFICATION;
		boolean messageAllowed = switch (code) {
			case PRECONDITION, PUBLISH_REFUSED, CONVERSION_LOSES_DATA, RESTORE_REFUSED, RESTORE_CONFLICT -> true;
			default -> false;
		};
		return (versionAllowed || currentVersion.isEmpty()) && (messageAllowed || message.isEmpty());
	}
}
