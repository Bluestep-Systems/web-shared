package dev.bluestep.global.dto.globaluserinvite;

import java.util.Objects;

import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;

/**
 * An invitation kind that binds its address to one domain (6.30.0, CU-1k5g91btxjk): today a fleet super's, to
 * {@code bluestep.net}.
 *
 * @param kind   the kind
 * @param domain the domain the address must end in, after the {@code @}, case ignored, no subdomains
 */
public record InviteKindEmailDomain(GlobalUserKind kind, String domain) {

	/** Requires both. */
	public InviteKindEmailDomain {
		Objects.requireNonNull(kind, "kind");
		Objects.requireNonNull(domain, "domain");
	}
}
