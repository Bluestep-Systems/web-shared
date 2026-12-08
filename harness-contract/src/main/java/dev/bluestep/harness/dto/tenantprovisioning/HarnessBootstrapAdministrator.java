package dev.bluestep.harness.dto.tenantprovisioning;

import java.util.Objects;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The account the engine makes as the new tenant's primary administrator (1.3.0). It is locked: web generates a random
 * password inside the worker and discards it, and gives it no email, so no person signs in to it and no reset can reach
 * one. Its name is {@code "<organization name> Administrator"}. In a copy it replaces the source administrator's
 * credentials. The person who will administer the tenant comes through web-global (invitation or grant), never through
 * this account. There is no password member, and there never will be.
 *
 * @param username the account's username: {@code administrator} unless the fleet super typed one, held to web's
 *                 username rule; taken is refused, never renamed
 */
public record HarnessBootstrapAdministrator(@NotBlank @Size(max = MAX_USERNAME) String username) {

	/** The longest username the wire carries; web's own rule may be stricter. */
	public static final int MAX_USERNAME = 100;

	/** The username web-global sends when the fleet super typed none. */
	public static final String DEFAULT_USERNAME = "administrator";

	/** Requires the username. */
	public HarnessBootstrapAdministrator {
		Objects.requireNonNull(username, "username");
	}
}
