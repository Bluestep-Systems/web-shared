package dev.bluestep.harness.dto.repositories;

import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why web refused a repositories write, each mapping onto an existing Console refusal: a GraphQL error code
 * ({@link #consoleCode()}) and its {@code reason} ({@link #reason()}). No new top-level error type.
 */
public enum HarnessRepositoryRefusalCode {

	/**
	 * A GitSite deploys from the repository ({@code forge:<name>}), so a rename or delete would strand it. A
	 * default-branch move is never refused for this. Console: {@code CONFLICT}, {@code gitsite-references}.
	 */
	GITSITE_REFERENCES("CONFLICT", "gitsite-references"),

	/**
	 * Another general repository has the name, or the name is a former name of another repository that still
	 * redirects to it. Console: {@code CONFLICT}, {@code name-taken}.
	 */
	NAME_TAKEN("CONFLICT", "name-taken"),

	/** The repository has no branch of the name asked to be the default. Console: {@code CONFLICT}, {@code branch-missing}. */
	BRANCH_MISSING("CONFLICT", "branch-missing"),

	/** The repository has no commits, so there is nothing to deploy. Console: {@code PRECONDITION}, {@code repository-empty}. */
	REPOSITORY_EMPTY("PRECONDITION", "repository-empty"),

	/**
	 * The forge could not be asked, or did not answer; a later try may succeed. Unlike every other refusal, it does not
	 * say nothing was written: web answers it for a forge failure after any write began, so the outcome is unknown and
	 * the caller re-reads the repository. Console: {@code UNAVAILABLE}, {@code forge-unavailable}.
	 */
	FORGE_UNAVAILABLE("UNAVAILABLE", "forge-unavailable"),

	/**
	 * A value web will not take, naming the field ({@link HarnessRepositoryRefusal#field()}): a ref that names no
	 * branch, tag or commit to deploy, for one. Console: {@code PRECONDITION}, {@code invalid-request}.
	 */
	INVALID_REQUEST("PRECONDITION", "invalid-request"),

	/**
	 * A value this reader's contract does not know: what one added after the repositories wire's first version binds
	 * as. Never sent by web; a reader treats the write as refused for a reason it cannot name.
	 */
	UNKNOWN("", "");

	private final String consoleCode;

	private final String reason;

	HarnessRepositoryRefusalCode(String consoleCode, String reason) {
		this.consoleCode = consoleCode;
		this.reason = reason;
	}

	/**
	 * The Console GraphQL error code this refusal is served as.
	 *
	 * @return {@code CONFLICT}, {@code PRECONDITION} or {@code UNAVAILABLE}; empty for {@link #UNKNOWN}, which a
	 *         gateway serves as its own generic failure
	 */
	public Optional<String> consoleCode() {
		return consoleCode.isEmpty() ? Optional.empty() : Optional.of(consoleCode);
	}

	/**
	 * The Console refusal's {@code reason}, the gateway's REST reason beside the code.
	 *
	 * @return the reason, kebab-case; empty for {@link #UNKNOWN}
	 */
	public Optional<String> reason() {
		return reason.isEmpty() ? Optional.empty() : Optional.of(reason);
	}

	/**
	 * Binds a wire value by exact constant name only, anything else as {@link #UNKNOWN}.
	 *
	 * @param name the wire value
	 * @return the constant
	 */
	@JsonCreator(mode = JsonCreator.Mode.DELEGATING)
	public static HarnessRepositoryRefusalCode fromWire(String name) {
		for (HarnessRepositoryRefusalCode value : values()) {
			if (value.name().equals(name)) {
				return value;
			}
		}
		return UNKNOWN;
	}
}
