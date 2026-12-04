package dev.bluestep.global.dto.selftoken;

import java.util.Objects;
import java.util.UUID;

/**
 * A token's {@code refreshable} flag as it now stands (6.24.0, CU-1k5g91btqvr): the {@code 200} of a
 * {@link SelfTokenRefreshableRequest}. Setting the value it already holds changes nothing and answers it.
 *
 * @param id          the token's id
 * @param refreshable whether a rotation may now give it a new lifetime
 */
public record SelfTokenRefreshable(UUID id, boolean refreshable) {

	public SelfTokenRefreshable {
		Objects.requireNonNull(id, "id");
	}
}
