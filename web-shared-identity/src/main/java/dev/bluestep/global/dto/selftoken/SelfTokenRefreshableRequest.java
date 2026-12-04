package dev.bluestep.global.dto.selftoken;

import org.jspecify.annotations.Nullable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.NotNull;

/**
 * Turning a token's {@code refreshable} flag on or off (6.24.0, CU-1k5g91btqvr): {@code PATCH /self-tokens/{id}},
 * {@code PATCH /my-account/access-tokens/{id}} and {@code PATCH /console-global-users/{classid}/{seqnum}/access-tokens/{id}}.
 * Answered with a {@link SelfTokenRefreshable}. Turning it on through My Account or the Console needs a step-up ticket;
 * turning it off never does.
 *
 * @param refreshable the flag's new value; required ({@code @NotNull}: a nullable {@code Boolean} so that absence is
 *                    Bean Validation's 400 rather than Jackson's)
 */
public record SelfTokenRefreshableRequest(@NotNull @Nullable Boolean refreshable) {

	/** {@link #refreshable}, as an {@code Optional}. */
	public java.util.Optional<Boolean> optRefreshable() {
		return java.util.Optional.ofNullable(refreshable);
	}

	/** The flag's new value; {@code false} only for a request {@code @Valid} would have refused. */
	@JsonIgnore
	public boolean isOn() {
		return Boolean.TRUE.equals(refreshable);
	}
}
