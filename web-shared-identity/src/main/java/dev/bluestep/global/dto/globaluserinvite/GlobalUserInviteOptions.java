package dev.bluestep.global.dto.globaluserinvite;

import java.util.List;

import dev.bluestep.global.dto.consoleglobaluser.GlobalUserKind;
import dev.bluestep.global.dto.tenantaccess.ResellerKey;

/**
 * {@code GET /console-global-user-invites/options} (6.30.0, CU-1k5g91btxjk): what the acting account may invite now, as
 * web-global's invite policy answers it. Drives the Console's "Add global user" choices.
 *
 * @param kinds        the kinds it may invite; empty: no inviting at all
 * @param emailDomains for each kind that binds its address to a domain, the domain
 * @param resellers    the resellers it may invite a RESELLER_SUPER for
 */
public record GlobalUserInviteOptions(List<GlobalUserKind> kinds, List<InviteKindEmailDomain> emailDomains,
		List<ResellerKey> resellers) {

	/** Copies the lists. */
	public GlobalUserInviteOptions {
		kinds = List.copyOf(kinds);
		emailDomains = List.copyOf(emailDomains);
		resellers = List.copyOf(resellers);
	}
}
