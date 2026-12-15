package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Why web refused a repositories write.
 *
 * @param code    the reason, for a client to branch on; {@link HarnessRepositoryRefusalCode#UNKNOWN} only as a reader's
 *                binding of a newer one
 * @param field   one element with {@link HarnessRepositoryRefusalCode#INVALID_REQUEST}, the request property refused,
 *                as Console's GraphQL spells it; empty otherwise (a conflict Console serves with a field has its
 *                own code instead, such as {@link HarnessRepositoryRefusalCode#SITE_NAME_TAKEN})
 * @param message the reason in words, one line of plain text for the Console user, never naming another tenant's data
 */
public record HarnessRepositoryRefusal(
		@NotNull HarnessRepositoryRefusalCode code,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.FIELD_PATTERN) String> field,
		@NotNull @Size(max = MAX_MESSAGE_LENGTH) @Pattern(regexp = MESSAGE_PATTERN) String message) {

	/** The longest message. */
	public static final int MAX_MESSAGE_LENGTH = 500;

	/** One line: no control character, DEL, or line or paragraph separator. */
	public static final String MESSAGE_PATTERN = "(?s)^[^\\x00-\\x1F\\x7F-\\x9F\\u2028\\u2029]*$";

	/** Requires every component, and copies the list so a refusal cannot change once built. */
	public HarnessRepositoryRefusal {
		Objects.requireNonNull(code, "code");
		field = List.copyOf(Objects.requireNonNull(field, "field"));
		Objects.requireNonNull(message, "message");
	}

	/**
	 * A refusal that names no field.
	 *
	 * @param code    the reason
	 * @param message the reason in words
	 * @return the refusal
	 */
	public static HarnessRepositoryRefusal of(HarnessRepositoryRefusalCode code, String message) {
		return new HarnessRepositoryRefusal(code, List.of(), message);
	}

	/**
	 * An {@link HarnessRepositoryRefusalCode#INVALID_REQUEST} naming the field.
	 *
	 * @param field   the request property, as Console's GraphQL spells it
	 * @param message the reason in words
	 * @return the refusal
	 */
	public static HarnessRepositoryRefusal invalid(String field, String message) {
		return new HarnessRepositoryRefusal(HarnessRepositoryRefusalCode.INVALID_REQUEST, List.of(field), message);
	}

	/**
	 * A field is named exactly when the request was invalid ({@code UNKNOWN} is a reader's binding and is held to
	 * nothing).
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether the field agrees with the code
	 */
	@JsonIgnore
	@AssertTrue(message = "a field is named exactly for an invalid request")
	public boolean isFieldConsistentWithCode() {
		return code == HarnessRepositoryRefusalCode.UNKNOWN
			|| field.isEmpty() != (code == HarnessRepositoryRefusalCode.INVALID_REQUEST);
	}
}
