package dev.bluestep.harness.dto.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * One of a tenant's repositories as web joins the forge to the tenant's records: a list answer's row, and what a
 * create or update answers. Every forge fact is a list of at most one, empty when the forge said nothing (a
 * {@link HarnessRepositoryHealth#MISSING} row has only its record).
 *
 * @param id             the id web minted for it; what tree, file and blob requests name
 * @param kind           its kind; UNKNOWN only as a reader's binding of a newer one
 * @param name           at most one element, its name on the forge; empty for a {@link HarnessRepositoryHealth#MISSING}
 *                       row
 * @param forgeOrg       the forge org it lives in, for example {@code U900005-system}: a detail to show, never input
 * @param recordName     at most one element, what the record calls it (the script's, knowledge base's or component's
 *                       name); empty for a general repository and an orphan
 * @param recordContext  at most one element, where the record lives: for a script, its unit and form or report
 * @param knowledgeBaseId at most one element, web's id of the registered knowledge base, for a
 *                       {@link HarnessRepositoryKind#KNOWLEDGE_BASE} row with a record
 * @param publishMode    at most one element, the script's publish mode; empty for every other kind. A
 *                       {@code MARKETPLACE} script's row is its tenant's {@code -system} repository (normally
 *                       absent, so ORPHAN or simply no row), never the marketplace package's repository: no row, id or
 *                       read reaches the fleet-wide marketplace org
 * @param cloneUrl       at most one element, the {@code https} clone URL on the tenant's primary domain
 *                       ({@link HarnessRepositoryRules#CLONE_URL_PATTERN}: no userinfo, query or fragment); empty for
 *                       schema history (no git route serves it) and a row with no repository
 * @param defaultBranch  at most one element, the branch {@code HEAD} names (on an empty repository, one with no commits
 *                       yet), as the forge holds it ({@link HarnessRepositoryRules#DISPLAY_REF_PATTERN})
 * @param empty          at most one element, whether the repository has no commits; empty when the forge said nothing
 * @param updatedAt      at most one element, the forge's last-update time
 * @param commitCount    at most one element, commits on the default branch; for schema history, the number of applies
 * @param health         how it and the tenant's records agree; UNKNOWN only as a reader's binding of a newer one
 * @param gitSites       the GitSites deploying from it ({@code forge:<name>}), at most {@value #MAX_GIT_SITES}; empty
 *                       for every kind but general
 */
public record HarnessRepository(
		@NotNull @Valid HarnessRepositoryId id,
		@NotNull HarnessRepositoryKind kind,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.FORGE_NAME_PATTERN) String> name,
		@NotBlank @Size(max = 120) String forgeOrg,
		@NotNull @Size(max = 1) List<@NotBlank @Size(max = MAX_TEXT) String> recordName,
		@NotNull @Size(max = 1) List<@NotBlank @Size(max = MAX_TEXT) String> recordContext,
		@NotNull @Size(max = 1) List<@NotNull UUID> knowledgeBaseId,
		@NotNull @Size(max = 1) List<@NotNull HarnessScriptPublishMode> publishMode,
		@NotNull @Size(max = 1) List<@NotNull @Size(max = 2048) @Pattern(regexp = HarnessRepositoryRules.CLONE_URL_PATTERN) String> cloneUrl,
		@NotNull @Size(max = 1) List<@NotNull @Pattern(regexp = HarnessRepositoryRules.DISPLAY_REF_PATTERN) String> defaultBranch,
		@NotNull @Size(max = 1) List<@NotNull Boolean> empty,
		@NotNull @Size(max = 1) List<@NotNull Instant> updatedAt,
		@NotNull @Size(max = 1) List<@NotNull @PositiveOrZero Long> commitCount,
		@NotNull HarnessRepositoryHealth health,
		@NotNull @Size(max = MAX_GIT_SITES) List<@Valid @NotNull HarnessGitSiteRef> gitSites) {

	/** The most GitSites one row names. */
	public static final int MAX_GIT_SITES = 100;

	/** The longest record name or context. */
	public static final int MAX_TEXT = 500;

	/** Requires every component, and copies the lists so a row cannot change once built. */
	public HarnessRepository {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(kind, "kind");
		name = List.copyOf(Objects.requireNonNull(name, "name"));
		Objects.requireNonNull(forgeOrg, "forgeOrg");
		recordName = List.copyOf(Objects.requireNonNull(recordName, "recordName"));
		recordContext = List.copyOf(Objects.requireNonNull(recordContext, "recordContext"));
		knowledgeBaseId = List.copyOf(Objects.requireNonNull(knowledgeBaseId, "knowledgeBaseId"));
		publishMode = List.copyOf(Objects.requireNonNull(publishMode, "publishMode"));
		cloneUrl = List.copyOf(Objects.requireNonNull(cloneUrl, "cloneUrl"));
		defaultBranch = List.copyOf(Objects.requireNonNull(defaultBranch, "defaultBranch"));
		empty = List.copyOf(Objects.requireNonNull(empty, "empty"));
		updatedAt = List.copyOf(Objects.requireNonNull(updatedAt, "updatedAt"));
		commitCount = List.copyOf(Objects.requireNonNull(commitCount, "commitCount"));
		Objects.requireNonNull(health, "health");
		gitSites = List.copyOf(Objects.requireNonNull(gitSites, "gitSites"));
	}

	/**
	 * The row agrees with itself: the id names the row's kind and (when the forge has it) its name; a
	 * {@link HarnessRepositoryHealth#MISSING} row has no forge facts; only a script has a publish mode, only a knowledge
	 * base a knowledge base id, only a general repository GitSites. A row of a newer web's kind or health is held to the
	 * id alone.
	 *
	 * <p>{@code @JsonIgnore}: an {@code @AssertTrue} method is a JavaBeans getter, and is no wire property.</p>
	 *
	 * @return whether it agrees
	 */
	@JsonIgnore
	@AssertTrue(message = "the row must agree with its id, kind and health")
	public boolean isConsistent() {
		if (kind == HarnessRepositoryKind.UNKNOWN) {
			return true;
		}
		if (id.kind() != kind || !name.stream().allMatch(id.name()::equals)) {
			return false;
		}
		if (health == HarnessRepositoryHealth.MISSING && !(name.isEmpty() && cloneUrl.isEmpty()
				&& defaultBranch.isEmpty() && empty.isEmpty() && updatedAt.isEmpty() && commitCount.isEmpty())) {
			return false;
		}
		return (kind == HarnessRepositoryKind.SCRIPT || publishMode.isEmpty())
			&& (kind == HarnessRepositoryKind.KNOWLEDGE_BASE || knowledgeBaseId.isEmpty())
			&& (kind == HarnessRepositoryKind.GENERAL || gitSites.isEmpty());
	}
}
