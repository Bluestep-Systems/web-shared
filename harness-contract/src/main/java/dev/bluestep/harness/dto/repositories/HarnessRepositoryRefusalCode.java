package dev.bluestep.harness.dto.repositories;

import java.util.Optional;

import com.fasterxml.jackson.annotation.JsonCreator;

/**
 * Why web refused a repositories write, each mapping onto an existing Console refusal: a GraphQL error code
 * ({@link #consoleCode()}) and its {@code reason} ({@link #reason()}). No new top-level error type.
 */
public enum HarnessRepositoryRefusalCode {

	/**
	 * A GitSite deploys from the repository ({@code forge:<name>}), so a rename or delete would strand it; for {@code delete-custom-app} (1.10.0), another site deploys from the repository the deleted site does. A
	 * default-branch move is never refused for this. Console: {@code CONFLICT}, {@code gitsite-references}.
	 */
	GITSITE_REFERENCES("CONFLICT", "gitsite-references"),

	/**
	 * Another general repository has the name, or the name is a former name of another repository that still
	 * redirects to it; for {@code create-custom-app} (1.9.0), also a name a GitSite already deploys from
	 * ({@code forge:<name>}) while the repository is gone. Console: {@code CONFLICT}, {@code name-taken}.
	 */
	NAME_TAKEN("CONFLICT", "name-taken"),

	/** The repository has no branch of the name asked to be the default. Console: {@code CONFLICT}, {@code branch-missing}. */
	BRANCH_MISSING("CONFLICT", "branch-missing"),

	/** The repository has no commits, so there is nothing to deploy. Console: {@code PRECONDITION}, {@code repository-empty}. */
	REPOSITORY_EMPTY("PRECONDITION", "repository-empty"),

	/**
	 * The forge could not be asked, or did not answer; a later try may succeed. Unlike every other refusal, it does not
	 * say nothing was written: web answers it for a forge failure after any write began, so the outcome is unknown and
	 * the caller re-reads the repository. The exception is {@code delete-custom-app} (1.10.0): there a refused
	 * {@code FORGE_UNAVAILABLE} means nothing was deleted (the forge could not be asked before anything was), because a
	 * forge failure after the site is gone is {@code CHANGED} with {@code repositoryDeleted} false. Console:
	 * {@code UNAVAILABLE}, {@code forge-unavailable}.
	 */
	FORGE_UNAVAILABLE("UNAVAILABLE", "forge-unavailable"),

	/**
	 * A value web will not take, naming the field ({@link HarnessRepositoryRefusal#field()}): a ref that names no
	 * branch, tag or commit to deploy, for one; a new site's host that is reserved, for another. Console:
	 * {@code PRECONDITION}, {@code invalid-request}.
	 */
	INVALID_REQUEST("PRECONDITION", "invalid-request"),

	/**
	 * 1.9.0, {@code create-custom-app}: another site of the tenant has the name, case ignored. Nothing was written.
	 * Console: {@code CONFLICT}, {@code name-taken}, which the gateway serves with field {@code name} (where
	 * {@link #NAME_TAKEN} on the same operation is field {@code repositoryName}). A code of its own because a refusal
	 * names a field only for {@link #INVALID_REQUEST}.
	 */
	SITE_NAME_TAKEN("CONFLICT", "name-taken"),

	/**
	 * 1.9.0, {@code create-custom-app}: a site already answers on the host asked for, in any tenant this web serves, not
	 * only the path's: web routes a host to its tenant across the namespace, so a host bound twice would hand one
	 * tenant's traffic to another. Nothing was written. Console:
	 * {@code CONFLICT}, {@code name-taken}, which the gateway serves with field {@code domainPrefix}.
	 */
	DOMAIN_TAKEN("CONFLICT", "name-taken"),

	/**
	 * 1.9.0: the tenant's root unit has no primary administrator, whom web makes a new site as (never the actor), so
	 * there is no one to make it as. Nothing was written. Answered by {@code create-custom-app}, by {@code delete-custom-app} (1.10.0: web runs the delete as the
	 * tenant's primary administrator too, and checks before any write), and by
	 * {@code deploy-gitsite} for a new site from a web on 1.9.0 (an earlier web answered that with a {@code 503}).
	 * Console: {@code PRECONDITION}, {@code no-tenant-administrator}.
	 */
	NO_TENANT_ADMINISTRATOR("PRECONDITION", "no-tenant-administrator"),

	/**
	 * 1.10.0, {@code delete-custom-app}: the tenant has no site of that id, or the site is not a GitSite (an unknown id
	 * and a site of another kind answer the same). Nothing was deleted. Console: {@code NOT_FOUND}, {@code site-not-found}.
	 */
	SITE_NOT_FOUND("NOT_FOUND", "site-not-found"),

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
	 * @return {@code CONFLICT}, {@code PRECONDITION}, {@code UNAVAILABLE} or {@code NOT_FOUND}; empty for {@link #UNKNOWN}, which a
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
