package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * A GitSite of the tenant (Console's Custom App): one deploying from a general repository, or the one a deploy wrote.
 *
 * @param id   web's key text of the site, {@code <classid>___<seqnum>} ({@link HarnessRepositoryRules#SITE_ID_PATTERN})
 * @param name the site's name
 * @param host at most one element, the host it serves on, lower case, no scheme or port; empty for a site with no
 *             domain (web lets a site have none), which still lists and still takes a deploy
 */
public record HarnessGitSiteRef(
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_ID_PATTERN) String id,
		@NotBlank @Size(max = 200) String name,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HOST_PATTERN) String> host) {

	/** A DNS host name ({@link HarnessRepositoryRules#HOST}), the whole value. */
	public static final String HOST_PATTERN = "^" + HarnessRepositoryRules.HOST + "$";

	/** Requires every component, and copies the list so a site cannot change once built. */
	public HarnessGitSiteRef {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(name, "name");
		host = List.copyOf(Objects.requireNonNull(host, "host"));
	}
}
