package dev.bluestep.global.dto.tenantprovisioning;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

/**
 * {@code GET /tenant-provisioning/username-checks?username=&namespace=[&source=]} (6.38.0): whether the new tenant's
 * locked bootstrap administrator may have this username. With a source (a copy), web's username rule and the source's
 * accounts (its primary administrator excepted: the copy turns that account into the bootstrap administrator), asked
 * of the source's web; without one (the template), the rule only, asked of the destination {@code namespace}'s web.
 * Advisory: the job fails rather than rename.
 *
 * @param username  the username asked about
 * @param available whether it may be used
 * @param reason    why not ({@code USERNAME_INVALID}, {@code USERNAME_TAKEN}, {@code SOURCE_NOT_FOUND},
 *                  {@code SOURCE_NAMESPACE_UNAVAILABLE}); absent when available
 */
public record TenantProvisioningUsernameCheck(String username, boolean available,
		@Nullable TenantProvisioningReason reason) {

	/** Requires the username. */
	public TenantProvisioningUsernameCheck {
		Objects.requireNonNull(username, "username");
	}

	/** {@link #reason}, as an {@code Optional}. */
	public Optional<TenantProvisioningReason> optReason() {
		return Optional.ofNullable(reason);
	}
}
