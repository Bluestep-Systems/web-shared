package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;

/**
 * Whether an invitation kind collects a phone now (6.32.0, CU-1k5g91btxx4).
 *
 * @param kind        the kind
 * @param requirement whether a create gives a phone for it, and the invitee proves it
 */
public record InviteKindPhone(GlobalUserKind kind, InvitePhoneRequirement requirement) {

	/** Requires both. */
	public InviteKindPhone {
		Objects.requireNonNull(kind, "kind");
		Objects.requireNonNull(requirement, "requirement");
	}
}
