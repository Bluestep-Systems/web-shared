package dev.bluestep.harness.dto.repositories;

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
 * @param host the host it serves on, lower case, no scheme or port
 */
public record HarnessGitSiteRef(
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_ID_PATTERN) String id,
		@NotBlank @Size(max = 200) String name,
		@NotNull @Size(max = 253) @Pattern(regexp = HOST_PATTERN) String host) {

	/** A DNS host name: dot-separated labels of lowercase letters, digits and inner {@code -}. */
	public static final String HOST_PATTERN = "^(?=.{1,253}$)[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?)*$";

	/** Requires every component; the constraints are Bean Validation's to check. */
	public HarnessGitSiteRef {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(host, "host");
	}
}
