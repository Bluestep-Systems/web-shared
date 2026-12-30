package dev.bluestep.global.dto.tenantrequest;

import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.bluestep.global.dto.tenantaccess.GlobalUserKey;

/**
 * Who asked for a tenant (6.64.0), as the account reads now. For true supers only. {@link #toString()} prints the key
 * only.
 *
 * @param user     the account's key
 * @param name     first and last name, else the username; absent when the account holds neither
 * @param username the username, when it has one
 * @param email    the address, when it has one
 */
public record TenantRequester(GlobalUserKey user, @Nullable String name, @Nullable String username,
		@Nullable String email) {

	/** Requires the key. */
	public TenantRequester {
		Objects.requireNonNull(user, "user");
	}

	/** {@link #name}, as an {@code Optional}. */
	public Optional<String> optName() {
		return Optional.ofNullable(name);
	}

	/** {@link #username}, as an {@code Optional}. */
	public Optional<String> optUsername() {
		return Optional.ofNullable(username);
	}

	/** {@link #email}, as an {@code Optional}. */
	public Optional<String> optEmail() {
		return Optional.ofNullable(email);
	}

	/** The key; the rest redacted. */
	@Override
	public String toString() {
		return "TenantRequester[user=" + user + ", name=<redacted>, username=<redacted>, email=<redacted>]";
	}
}
