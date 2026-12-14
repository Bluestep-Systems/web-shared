package dev.bluestep.harness.dto.repositories;

import java.util.List;
import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * One site of the tenant, of any kind (1.8.0): a row of {@link HarnessTenantSites}.
 *
 * <p>The id is web's key text, {@code <classid>___<seqnum>}, whatever the kind; only a {@link HarnessSiteKind#GIT} id is
 * accepted by {@code deploy-gitsite} (as {@link HarnessGitSiteRef#id()} is). The list a tenant's sites come in excludes
 * trashed sites.</p>
 *
 * @param id   web's key text of the site, {@code <classid>___<seqnum>} ({@link HarnessRepositoryRules#SITE_ID_PATTERN})
 * @param name the site's name
 * @param host at most one element, the host it serves on, lower case, no scheme or port; empty for a site with no domain
 * @param kind what kind of site it is; UNKNOWN only as a reader's binding of a newer one
 */
public record HarnessSiteRef(
		@NotNull @Pattern(regexp = HarnessRepositoryRules.SITE_ID_PATTERN) String id,
		@NotBlank @Size(max = 200) String name,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessGitSiteRef.HOST_PATTERN) String> host,
		@NotNull HarnessSiteKind kind) {

	/** Requires every component, and copies the list so a site cannot change once built. */
	public HarnessSiteRef {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(name, "name");
		host = List.copyOf(Objects.requireNonNull(host, "host"));
		Objects.requireNonNull(kind, "kind");
	}
}
