package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

/**
 * The single sign-on an invitation insists on for its email proof, as the invitee sees it (6.30.0, CU-1k5g91btxjk).
 * Never the tenant's id: only words to show.
 *
 * @param provider         the gateway's provider id, e.g. {@code microsoft}
 * @param organizationName whose directory: BlueStep, or later a reseller's name
 */
public record InvitationRequiredSignIn(String provider, String organizationName) {

	/** Requires both. */
	public InvitationRequiredSignIn {
		Objects.requireNonNull(provider, "provider");
		Objects.requireNonNull(organizationName, "organizationName");
	}
}
